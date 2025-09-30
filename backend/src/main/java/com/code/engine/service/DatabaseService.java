package com.code.engine.service;

import com.code.engine.model.DatabaseConfig;
import java.util.List;
import java.util.Map;

public interface DatabaseService {
    DatabaseConfig saveConfig(DatabaseConfig config);
    List<DatabaseConfig> getAllConfigs();
    DatabaseConfig getConfigById(Long id);
    void deleteConfig(Long id);
    List<String> getTableNames(Long configId);
    Map<String, Object> getTableInfo(Long configId, String tableName);
    List<Map<String, Object>> queryTableData(Long configId, String tableName, int page, int size);
    void exportTableData(Long configId, String tableName);
    void importTableData(Long configId, String tableName, List<Map<String, Object>> data);
} 