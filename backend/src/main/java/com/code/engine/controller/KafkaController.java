package com.code.engine.controller;

import com.code.engine.model.KafkaConfig;
import com.code.engine.service.KafkaConfigService;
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
@RequestMapping("/api/kafka")
@CrossOrigin(origins = "*")
public class KafkaController {

    private static final Logger logger = LoggerFactory.getLogger(KafkaController.class);

    @Autowired
    private KafkaConfigService kafkaConfigService;

    @PostMapping("/config")
    public ResponseEntity<?> saveConfig(@RequestBody KafkaConfig config) {
        try {
            KafkaConfig savedConfig = kafkaConfigService.save(config);
            logger.info("保存Kafka配置成功: {}", savedConfig.getId());
            return ResponseEntity.ok(savedConfig);
        } catch (Exception e) {
            logger.error("保存Kafka配置失败", e);
            return createErrorResponse("保存Kafka配置失败", e);
        }
    }

    @PutMapping("/config/{id}")
    public ResponseEntity<?> updateConfig(@PathVariable Long id, @RequestBody KafkaConfig config) {
        try {
            config.setId(id);
            KafkaConfig updatedConfig = kafkaConfigService.save(config);
            logger.info("更新Kafka配置成功: {}", id);
            return ResponseEntity.ok(updatedConfig);
        } catch (Exception e) {
            logger.error("更新Kafka配置失败: " + id, e);
            return createErrorResponse("更新Kafka配置失败", e);
        }
    }

    @GetMapping("/config")
    public ResponseEntity<?> getAllConfigs() {
        try {
            List<KafkaConfig> configs = kafkaConfigService.findAll();
            logger.info("获取所有Kafka配置成功，共{}个配置", configs.size());
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            logger.error("获取所有Kafka配置失败", e);
            return createErrorResponse("获取Kafka配置列表失败", e);
        }
    }

    @GetMapping("/config/{id}")
    public ResponseEntity<?> getConfig(@PathVariable Long id) {
        try {
            KafkaConfig config = kafkaConfigService.findById(id);
            if (config == null) {
                logger.warn("未找到ID为{}的Kafka配置", id);
                return ResponseEntity.notFound().build();
            }
            logger.info("获取Kafka配置成功: {}", id);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            logger.error("获取Kafka配置失败: " + id, e);
            return createErrorResponse("获取Kafka配置详情失败", e);
        }
    }

    @DeleteMapping("/config/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable Long id) {
        try {
            kafkaConfigService.delete(id);
            logger.info("删除Kafka配置成功: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除Kafka配置失败: " + id, e);
            return createErrorResponse("删除Kafka配置失败", e);
        }
    }

    @GetMapping("/connect/{configId}")
    public ResponseEntity<?> testConnection(@PathVariable Long configId) {
        try {
            boolean result = kafkaConfigService.testConnection(configId);
            logger.info("测试Kafka连接{}: {}", result ? "成功" : "失败", configId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("测试Kafka连接失败: " + configId, e);
            return createErrorResponse("测试Kafka连接失败", e);
        }
    }

    @GetMapping("/topics/{configId}")
    public ResponseEntity<?> getTopics(@PathVariable Long configId) {
        try {
            List<String> topics = kafkaConfigService.getTopics(configId);
            logger.info("获取Kafka主题列表成功: {}, 共{}个主题", configId, topics.size());
            return ResponseEntity.ok(topics);
        } catch (Exception e) {
            logger.error("获取Kafka主题列表失败: " + configId, e);
            return createErrorResponse("获取Kafka主题列表失败", e);
        }
    }

    @GetMapping("/topics/{configId}/{topicName}")
    public ResponseEntity<?> getTopicInfo(
            @PathVariable Long configId,
            @PathVariable String topicName) {
        try {
            Map<String, Object> topicInfo = kafkaConfigService.getTopicInfo(configId, topicName);
            logger.info("获取Kafka主题信息成功: {}.{}", configId, topicName);
            return ResponseEntity.ok(topicInfo);
        } catch (Exception e) {
            logger.error("获取Kafka主题信息失败: " + configId + "." + topicName, e);
            return createErrorResponse("获取Kafka主题信息失败", e);
        }
    }

    @GetMapping("/messages/{configId}/{topicName}")
    public ResponseEntity<?> getMessages(
            @PathVariable Long configId,
            @PathVariable String topicName,
            @RequestParam(defaultValue = "10") int count) {
        try {
            List<Map<String, Object>> messages = kafkaConfigService.getMessages(configId, topicName, count);
            logger.info("获取Kafka消息成功: {}.{}, 请求数量:{}, 实际获取:{}", 
                configId, topicName, count, messages.size());
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("获取Kafka消息失败: " + configId + "." + topicName, e);
            return createErrorResponse("获取Kafka消息失败", e);
        }
    }

    @PostMapping("/messages/{configId}/{topicName}")
    public ResponseEntity<?> sendMessage(
            @PathVariable Long configId,
            @PathVariable String topicName,
            @RequestParam(required = false) String key,
            @RequestBody String message) {
        try {
            kafkaConfigService.sendMessage(configId, topicName, key, message);
            logger.info("发送Kafka消息成功: {}.{}, key:{}", configId, topicName, key);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("发送Kafka消息失败: " + configId + "." + topicName, e);
            return createErrorResponse("发送Kafka消息失败", e);
        }
    }
    
    private ResponseEntity<Map<String, String>> createErrorResponse(String message, Exception e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", message);
        errorResponse.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
} 