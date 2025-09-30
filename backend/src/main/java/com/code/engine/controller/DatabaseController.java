package com.code.engine.controller;

import com.code.engine.model.DatabaseConfig;
import com.code.engine.service.DatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/database")
@CrossOrigin(origins = "*")
public class DatabaseController {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseController.class);

    @Autowired
    private DatabaseService databaseService;

    @PostMapping("/config")
    public ResponseEntity<?> saveConfig(@RequestBody DatabaseConfig config) {
        try {
            DatabaseConfig savedConfig = databaseService.saveConfig(config);
            logger.info("保存数据库配置成功: {}", savedConfig.getId());
            return ResponseEntity.ok(savedConfig);
        } catch (Exception e) {
            logger.error("保存数据库配置失败", e);
            return createErrorResponse("保存数据库配置失败", e);
        }
    }

    @PutMapping("/config/{id}")
    public ResponseEntity<?> updateConfig(@PathVariable Long id, @RequestBody DatabaseConfig config) {
        try {
            config.setId(id);
            DatabaseConfig updatedConfig = databaseService.saveConfig(config);
            logger.info("更新数据库配置成功: {}", id);
            return ResponseEntity.ok(updatedConfig);
        } catch (Exception e) {
            logger.error("更新数据库配置失败: " + id, e);
            return createErrorResponse("更新数据库配置失败", e);
        }
    }

    @GetMapping("/config")
    public ResponseEntity<?> getAllConfigs() {
        try {
            List<DatabaseConfig> configs = databaseService.getAllConfigs();
            logger.info("获取所有数据库配置成功，共{}个配置", configs.size());
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            logger.error("获取所有数据库配置失败", e);
            return createErrorResponse("获取数据库配置列表失败", e);
        }
    }

    @GetMapping("/config/{id}")
    public ResponseEntity<?> getConfig(@PathVariable Long id) {
        try {
            DatabaseConfig config = databaseService.getConfigById(id);
            if (config == null) {
                logger.warn("未找到ID为{}的数据库配置", id);
                return ResponseEntity.notFound().build();
            }
            logger.info("获取数据库配置成功: {}", id);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            logger.error("获取数据库配置失败: " + id, e);
            return createErrorResponse("获取数据库配置详情失败", e);
        }
    }

    @PostMapping("/config/copy/{id}")
    public ResponseEntity<?> copyConfig(@PathVariable Long id) {
        try {
            DatabaseConfig original = databaseService.getConfigById(id);
            if (original == null) {
                logger.warn("未找到ID为{}的数据库配置，无法复制", id);
                return ResponseEntity.notFound().build();
            }
            
            // 创建新的配置对象并复制属性
            DatabaseConfig copy = new DatabaseConfig();
            copy.setName(original.getName() + " - 副本");
            copy.setHost(original.getHost());
            copy.setPort(original.getPort());
            copy.setDbName(original.getDbName());
            copy.setUsername(original.getUsername());
            copy.setPassword(original.getPassword());
            
            // 保存并返回新配置
            DatabaseConfig savedCopy = databaseService.saveConfig(copy);
            logger.info("复制数据库配置成功: {} -> {}", id, savedCopy.getId());
            return ResponseEntity.ok(savedCopy);
        } catch (Exception e) {
            logger.error("复制数据库配置失败: " + id, e);
            return createErrorResponse("复制数据库配置失败", e);
        }
    }

    @DeleteMapping("/config/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable Long id) {
        try {
            databaseService.deleteConfig(id);
            logger.info("删除数据库配置成功: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除数据库配置失败: " + id, e);
            return createErrorResponse("删除数据库配置失败", e);
        }
    }

    @GetMapping("/connect/{configId}")
    public ResponseEntity<?> testConnection(@PathVariable Long configId) {
        try {
            // 尝试连接并获取表列表，如果成功则返回 true
            List<String> tables = databaseService.getTableNames(configId);
            logger.info("测试数据库连接成功: {}, 共{}个表", configId, tables.size());
            return ResponseEntity.ok(true);
        } catch (Exception e) {
            // 如果连接失败，返回 false
            logger.error("测试数据库连接失败: " + configId, e);
            return ResponseEntity.ok(false);
        }
    }

    @GetMapping("/tables/{configId}")
    public ResponseEntity<?> getTableNames(@PathVariable Long configId) {
        try {
            List<String> tables = databaseService.getTableNames(configId);
            logger.info("获取数据库表名成功: {}, 共{}个表", configId, tables.size());
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            logger.error("获取数据库表名失败: " + configId, e);
            return createErrorResponse("获取数据库表名失败", e);
        }
    }

    @GetMapping("/tables/{configId}/{tableName}")
    public ResponseEntity<?> getTableInfo(
            @PathVariable Long configId,
            @PathVariable String tableName) {
        try {
            Map<String, Object> tableInfo = databaseService.getTableInfo(configId, tableName);
            logger.info("获取表信息成功: {}.{}", configId, tableName);
            return ResponseEntity.ok(tableInfo);
        } catch (Exception e) {
            logger.error("获取表信息失败: " + configId + "." + tableName, e);
            return createErrorResponse("获取表信息失败", e);
        }
    }

    @GetMapping("/data/{configId}/{tableName}")
    public ResponseEntity<?> queryTableData(
            @PathVariable Long configId,
            @PathVariable String tableName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<Map<String, Object>> data = databaseService.queryTableData(configId, tableName, page, size);
            logger.info("查询表数据成功: {}.{}, 页码:{}, 大小:{}, 共{}条记录", 
                configId, tableName, page, size, data.size());
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            logger.error("查询表数据失败: " + configId + "." + tableName, e);
            return createErrorResponse("查询表数据失败", e);
        }
    }

    @PostMapping("/import/{configId}/{tableName}")
    public ResponseEntity<?> importData(
            @PathVariable Long configId,
            @PathVariable String tableName,
            @RequestBody List<Map<String, Object>> data) {
        try {
            databaseService.importTableData(configId, tableName, data);
            logger.info("导入表数据成功: {}.{}, 共{}条记录", configId, tableName, data.size());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("导入表数据失败: " + configId + "." + tableName, e);
            return createErrorResponse("导入表数据失败", e);
        }
    }

    @GetMapping("/export/{configId}/{tableName}")
    public ResponseEntity<?> exportData(
            @PathVariable Long configId,
            @PathVariable String tableName) {
        try {
            databaseService.exportTableData(configId, tableName);
            logger.info("导出表数据成功: {}.{}", configId, tableName);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("导出表数据失败: " + configId + "." + tableName, e);
            return createErrorResponse("导出表数据失败", e);
        }
    }
    
    private ResponseEntity<Map<String, String>> createErrorResponse(String message, Exception e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", message);
        errorResponse.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
} 