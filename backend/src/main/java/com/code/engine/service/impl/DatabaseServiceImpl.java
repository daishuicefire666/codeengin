package com.code.engine.service.impl;

import com.code.engine.model.DatabaseConfig;
import com.code.engine.repository.DatabaseConfigRepository;
import com.code.engine.service.DatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@Service
@Transactional(rollbackFor = Exception.class)
public class DatabaseServiceImpl implements DatabaseService {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseServiceImpl.class);

    @Autowired
    private DatabaseConfigRepository databaseConfigRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public DatabaseConfig saveConfig(DatabaseConfig config) {
        try {
            return databaseConfigRepository.save(config);
        } catch (Exception e) {
            logger.error("保存数据库配置失败", e);
            throw new RuntimeException("保存数据库配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatabaseConfig> getAllConfigs() {
        try {
            return databaseConfigRepository.findAll();
        } catch (Exception e) {
            logger.error("获取所有数据库配置失败", e);
            throw new RuntimeException("获取所有数据库配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DatabaseConfig getConfigById(Long id) {
        try {
            return databaseConfigRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("数据库配置不存在: ID=" + id));
        } catch (Exception e) {
            logger.error("获取数据库配置失败: " + id, e);
            throw new RuntimeException("获取数据库配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void deleteConfig(Long id) {
        try {
            databaseConfigRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除数据库配置失败: " + id, e);
            throw new RuntimeException("删除数据库配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> getTableNames(Long configId) {
        DatabaseConfig config = getConfigById(configId);
        List<String> tableNames = new ArrayList<>();
        
        try (Connection conn = getConnection(config)) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet rs = metaData.getTables(config.getDbName(), null, "%", new String[]{"TABLE"});
            
            while (rs.next()) {
                tableNames.add(rs.getString("TABLE_NAME"));
            }
            
            logger.info("获取表名成功，共{}个表", tableNames.size());
            return tableNames;
        } catch (SQLException e) {
            logger.error("获取表名失败: " + configId, e);
            throw new RuntimeException("获取表名失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getTableInfo(Long configId, String tableName) {
        DatabaseConfig config = getConfigById(configId);
        Map<String, Object> tableInfo = new HashMap<>();
        List<Map<String, Object>> columns = new ArrayList<>();
        
        try (Connection conn = getConnection(config)) {
            // 获取表结构信息
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columnsRs = metaData.getColumns(config.getDbName(), null, tableName, "%");
            
            while (columnsRs.next()) {
                Map<String, Object> column = new HashMap<>();
                column.put("name", columnsRs.getString("COLUMN_NAME"));
                column.put("type", columnsRs.getString("TYPE_NAME"));
                column.put("size", columnsRs.getInt("COLUMN_SIZE"));
                column.put("nullable", columnsRs.getBoolean("NULLABLE"));
                column.put("defaultValue", columnsRs.getString("COLUMN_DEF"));
                columns.add(column);
            }
            
            // 获取主键信息
            List<String> primaryKeys = new ArrayList<>();
            ResultSet pkRs = metaData.getPrimaryKeys(config.getDbName(), null, tableName);
            
            while (pkRs.next()) {
                primaryKeys.add(pkRs.getString("COLUMN_NAME"));
            }
            
            // 获取表的记录数
            Statement stmt = conn.createStatement();
            ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName);
            long recordCount = 0;
            
            if (countRs.next()) {
                recordCount = countRs.getLong(1);
            }
            
            tableInfo.put("name", tableName);
            tableInfo.put("columns", columns);
            tableInfo.put("primaryKeys", primaryKeys);
            tableInfo.put("recordCount", recordCount);
            
            logger.info("获取表信息成功: {}.{}", configId, tableName);
            return tableInfo;
        } catch (SQLException e) {
            logger.error("获取表信息失败: " + configId + "." + tableName, e);
            throw new RuntimeException("获取表信息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> queryTableData(Long configId, String tableName, int page, int size) {
        DatabaseConfig config = getConfigById(configId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        try (Connection conn = getConnection(config)) {
            Statement stmt = conn.createStatement();
            int offset = (page - 1) * size;
            String sql = String.format("SELECT * FROM %s LIMIT %d OFFSET %d", tableName, size, offset);
            ResultSet rs = stmt.executeQuery(sql);
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                
                result.add(row);
            }
            
            logger.info("查询表数据成功: {}.{}, 页码:{}, 大小:{}, 返回{}条记录", 
                configId, tableName, page, size, result.size());
            return result;
        } catch (SQLException e) {
            logger.error("查询表数据失败: " + configId + "." + tableName, e);
            throw new RuntimeException("查询表数据失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void importTableData(Long configId, String tableName, List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            logger.warn("导入数据为空: {}.{}", configId, tableName);
            return;
        }
        
        DatabaseConfig config = getConfigById(configId);
        
        try (Connection conn = getConnection(config)) {
            conn.setAutoCommit(false);
            
            // 获取表结构
            Map<String, Object> tableInfo = getTableInfo(configId, tableName);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> columns = (List<Map<String, Object>>) tableInfo.get("columns");
            
            // 构建插入SQL
            StringBuilder sql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
            StringBuilder placeholders = new StringBuilder();
            
            for (Map<String, Object> column : columns) {
                sql.append(column.get("name")).append(", ");
                placeholders.append("?, ");
            }
            
            sql.setLength(sql.length() - 2);
            placeholders.setLength(placeholders.length() - 2);
            sql.append(") VALUES (").append(placeholders).append(")");
            
            // 执行批量插入
            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                for (Map<String, Object> row : data) {
                    int paramIndex = 1;
                    
                    for (Map<String, Object> column : columns) {
                        String columnName = (String) column.get("name");
                        pstmt.setObject(paramIndex++, row.get(columnName));
                    }
                    
                    pstmt.addBatch();
                }
                
                int[] results = pstmt.executeBatch();
                conn.commit();
                
                logger.info("导入表数据成功: {}.{}, 共{}条记录", configId, tableName, results.length);
            } catch (SQLException e) {
                conn.rollback();
                logger.error("导入表数据失败: " + configId + "." + tableName, e);
                throw new RuntimeException("导入表数据失败: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            logger.error("导入表数据失败: " + configId + "." + tableName, e);
            throw new RuntimeException("导入表数据失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void exportTableData(Long configId, String tableName) {
        // 实现导出功能
        logger.info("导出表数据: {}.{}", configId, tableName);
        // 这里可以实现导出为CSV或Excel的功能
    }

    private Connection getConnection(DatabaseConfig config) throws SQLException {
        try {
            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                    config.getHost(), config.getPort(), config.getDbName());
            
            Properties props = new Properties();
            props.setProperty("user", config.getUsername());
            props.setProperty("password", config.getPassword());
            
            Connection conn = DriverManager.getConnection(url, props);
            logger.debug("数据库连接成功: {}@{}:{}/{}", 
                config.getUsername(), config.getHost(), config.getPort(), config.getDbName());
            return conn;
        } catch (SQLException e) {
            logger.error("数据库连接失败: " + config.getName(), e);
            throw new SQLException("数据库连接失败: " + e.getMessage(), e);
        }
    }
} 