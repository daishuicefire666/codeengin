package com.code.engine.service.impl;

import com.code.engine.model.DatabaseConfig;
import com.code.engine.service.DatabaseConfigService;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@Service
public class DatabaseConfigServiceImpl implements DatabaseConfigService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<DatabaseConfig> findAll() {
        return entityManager.createQuery("from DatabaseConfig", DatabaseConfig.class).getResultList();
    }

    @Override
    @Transactional
    public DatabaseConfig save(DatabaseConfig config) {
        if (config.getId() == null) {
            entityManager.persist(config);
            return config;
        } else {
            return entityManager.merge(config);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        if (config != null) {
            entityManager.remove(config);
        }
    }

    @Override
    public List<String> connectAndGetTables(Long id) {
        DatabaseConfig config = entityManager.find(DatabaseConfig.class, id);
        List<String> tables = new ArrayList<>();
        
        if (config != null) {
            String url = String.format("jdbc:mysql://%s:%d/%s", config.getHost(), config.getPort(), config.getDbName());
            try (Connection conn = DriverManager.getConnection(url, config.getUsername(), config.getPassword())) {
                DatabaseMetaData metaData = conn.getMetaData();
                ResultSet rs = metaData.getTables(config.getDbName(), null, "%", new String[]{"TABLE"});
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to connect to database", e);
            }
        }
        
        return tables;
    }
} 