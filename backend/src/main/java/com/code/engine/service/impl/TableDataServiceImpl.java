package com.code.engine.service.impl;

import com.alibaba.excel.EasyExcel;
import com.code.engine.model.DatabaseConfig;
import com.code.engine.service.TableDataService;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.sql.*;
import java.util.*;

@Service
public class TableDataServiceImpl implements TableDataService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Map<String, Object> getTableInfo(Long id) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        Map<String, Object> result = new HashMap<>();
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                DatabaseMetaData metaData = conn.getMetaData();
                ResultSet columns = metaData.getColumns(config.getDbName(), null, "%", "%");
                
                List<Map<String, String>> columnList = new ArrayList<>();
                while (columns.next()) {
                    Map<String, String> column = new HashMap<>();
                    column.put("name", columns.getString("COLUMN_NAME"));
                    column.put("type", columns.getString("TYPE_NAME"));
                    column.put("comment", columns.getString("REMARKS"));
                    columnList.add(column);
                }
                
                result.put("tableName", config.getDbName());
                result.put("columns", columnList);
            } catch (Exception e) {
                throw new RuntimeException("Failed to get table info", e);
            }
        }
        
        return result;
    }

    @Override
    public Page<Map<String, Object>> getTableData(Long id, Pageable pageable) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        List<Map<String, Object>> data = new ArrayList<>();
        long total = 0;
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                // Get total count
                Statement countStmt = conn.createStatement();
                ResultSet countRs = countStmt.executeQuery("SELECT COUNT(*) FROM " + config.getDbName());
                if (countRs.next()) {
                    total = countRs.getLong(1);
                }
                
                // Get paginated data
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(String.format(
                    "SELECT * FROM %s LIMIT %d OFFSET %d",
                    config.getDbName(),
                    pageable.getPageSize(),
                    pageable.getOffset()
                ));
                
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnName(i), rs.getObject(i));
                    }
                    data.add(row);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to get table data", e);
            }
        }
        
        return new PageImpl<>(data, pageable, total);
    }

    @Override
    public Map<String, Object> createData(Long id, Map<String, Object> data) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                StringBuilder sql = new StringBuilder("INSERT INTO " + config.getDbName() + " (");
                StringBuilder values = new StringBuilder(") VALUES (");
                
                List<Object> params = new ArrayList<>();
                for (Map.Entry<String, Object> entry : data.entrySet()) {
                    if (params.size() > 0) {
                        sql.append(", ");
                        values.append(", ");
                    }
                    sql.append(entry.getKey());
                    values.append("?");
                    params.add(entry.getValue());
                }
                sql.append(values).append(")");
                
                PreparedStatement stmt = conn.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS);
                for (int i = 0; i < params.size(); i++) {
                    stmt.setObject(i + 1, params.get(i));
                }
                
                stmt.executeUpdate();
                
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    data.put("id", generatedKeys.getLong(1));
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to create data", e);
            }
        }
        
        return data;
    }

    @Override
    public Map<String, Object> updateData(Long id, String dataId, Map<String, Object> data) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                StringBuilder sql = new StringBuilder("UPDATE " + config.getDbName() + " SET ");
                
                List<Object> params = new ArrayList<>();
                for (Map.Entry<String, Object> entry : data.entrySet()) {
                    if (!entry.getKey().equals("id")) {
                        if (params.size() > 0) {
                            sql.append(", ");
                        }
                        sql.append(entry.getKey()).append(" = ?");
                        params.add(entry.getValue());
                    }
                }
                sql.append(" WHERE id = ?");
                params.add(dataId);
                
                PreparedStatement stmt = conn.prepareStatement(sql.toString());
                for (int i = 0; i < params.size(); i++) {
                    stmt.setObject(i + 1, params.get(i));
                }
                
                stmt.executeUpdate();
            } catch (Exception e) {
                throw new RuntimeException("Failed to update data", e);
            }
        }
        
        return data;
    }

    @Override
    public void deleteData(Long id, String dataId) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM " + config.getDbName() + " WHERE id = ?"
                );
                stmt.setString(1, dataId);
                stmt.executeUpdate();
            } catch (Exception e) {
                throw new RuntimeException("Failed to delete data", e);
            }
        }
    }

    @Override
    public void importData(Long id, MultipartFile file) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        
        if (config != null) {
            try {
                List<Map<String, Object>> dataList = EasyExcel.read(file.getInputStream())
                    .sheet()
                    .doReadSync();
                
                for (Map<String, Object> data : dataList) {
                    createData(id, data);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to import data", e);
            }
        }
    }

    @Override
    public byte[] exportData(Long id) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        
        if (config != null) {
            try (Connection conn = getConnection(config)) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM " + config.getDbName());
                
                List<Map<String, Object>> dataList = new ArrayList<>();
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnName(i), rs.getObject(i));
                    }
                    dataList.add(row);
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                EasyExcel.write(outputStream)
                    .sheet("数据")
                    .doWrite(dataList);
                
                return outputStream.toByteArray();
            } catch (Exception e) {
                throw new RuntimeException("Failed to export data", e);
            }
        }
        
        return new byte[0];
    }

    private Connection getConnection(DatabaseConfig config) throws SQLException {
        String url = String.format("jdbc:mysql://%s:%d/%s", config.getHost(), config.getPort(), config.getDbName());
        return DriverManager.getConnection(url, config.getUsername(), config.getPassword());
    }
} 