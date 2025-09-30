package com.code.engine.service.impl;

import com.code.engine.model.DatabaseConfig;
import com.code.engine.service.DatabaseService;
import com.code.engine.service.IncrementalQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IncrementalQueryServiceImpl implements IncrementalQueryService {

    private static final Logger logger = LoggerFactory.getLogger(IncrementalQueryServiceImpl.class);

    @Autowired
    private DatabaseService databaseService;

    @Override
    public String buildIncrementalSql(String originalSql, String incrementalField, String incrementalType, String lastValue) {
        if (originalSql == null || incrementalField == null || incrementalType == null) {
            return originalSql;
        }

        String sql = originalSql.trim();
        String whereClause = "";

        switch (incrementalType.toUpperCase()) {
            case "TIMESTAMP":
                if (lastValue != null && !lastValue.isEmpty()) {
                    whereClause = String.format(" AND %s > '%s'", incrementalField, lastValue);
                } else {
                    whereClause = String.format(" AND %s > NOW() - INTERVAL 1 DAY", incrementalField);
                }
                break;
            case "AUTO_INCREMENT":
                if (lastValue != null && !lastValue.isEmpty()) {
                    whereClause = String.format(" AND %s > %s", incrementalField, lastValue);
                }
                break;
            case "CUSTOM":
                if (lastValue != null && !lastValue.isEmpty()) {
                    whereClause = String.format(" AND %s > '%s'", incrementalField, lastValue);
                }
                break;
            default:
                logger.warn("不支持的增量类型: {}", incrementalType);
                return originalSql;
        }

        // 检查SQL是否已经有WHERE子句
        if (sql.toUpperCase().contains("WHERE")) {
            sql += whereClause;
        } else {
            sql += " WHERE 1=1" + whereClause;
        }

        // 添加ORDER BY子句确保数据顺序
        if (!sql.toUpperCase().contains("ORDER BY")) {
            sql += String.format(" ORDER BY %s ASC", incrementalField);
        }

        logger.debug("构建增量SQL: {}", sql);
        return sql;
    }

    @Override
    public List<Map<String, Object>> executeIncrementalQuery(Long dbConfigId, String originalSql, 
                                                           String incrementalField, String incrementalType, String lastValue) {
        try {
            String incrementalSql = buildIncrementalSql(originalSql, incrementalField, incrementalType, lastValue);
            
            DatabaseConfig dbConfig = databaseService.getConfigById(dbConfigId);
            if (dbConfig == null) {
                throw new RuntimeException("数据库配置不存在");
            }

            List<Map<String, Object>> result = new ArrayList<>();
            
            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                    dbConfig.getHost(), dbConfig.getPort(), dbConfig.getDbName());
            
            try (Connection connection = DriverManager.getConnection(
                    url, dbConfig.getUsername(), dbConfig.getPassword())) {
                
                try (PreparedStatement statement = connection.prepareStatement(incrementalSql)) {
                    try (ResultSet rs = statement.executeQuery()) {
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
                    }
                }
            }
            
            logger.info("增量查询执行成功: 数据库ID={}, 返回{}条记录", dbConfigId, result.size());
            return result;
            
        } catch (Exception e) {
            logger.error("增量查询执行失败", e);
            throw new RuntimeException("增量查询执行失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String getMaxIncrementalValue(Long dbConfigId, String originalSql, String incrementalField) {
        try {
            DatabaseConfig dbConfig = databaseService.getConfigById(dbConfigId);
            if (dbConfig == null) {
                throw new RuntimeException("数据库配置不存在");
            }

            // 构建获取最大值的SQL
            String maxValueSql = String.format("SELECT MAX(%s) as max_value FROM (%s) as subquery", 
                                              incrementalField, originalSql);

            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                    dbConfig.getHost(), dbConfig.getPort(), dbConfig.getDbName());

            try (Connection connection = DriverManager.getConnection(
                    url, dbConfig.getUsername(), dbConfig.getPassword())) {
                
                try (PreparedStatement statement = connection.prepareStatement(maxValueSql)) {
                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            Object maxValue = rs.getObject("max_value");
                            return maxValue != null ? maxValue.toString() : null;
                        }
                    }
                }
            }
            
            return null;
            
        } catch (Exception e) {
            logger.error("获取最大增量值失败", e);
            throw new RuntimeException("获取最大增量值失败: " + e.getMessage(), e);
        }
    }
}
