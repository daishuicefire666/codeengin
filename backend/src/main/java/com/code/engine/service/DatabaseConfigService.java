package com.code.engine.service;

import com.code.engine.model.DatabaseConfig;
import java.util.List;

public interface DatabaseConfigService {
    List<DatabaseConfig> findAll();
    DatabaseConfig save(DatabaseConfig config);
    void delete(Long id);
    List<String> connectAndGetTables(Long id);
} 