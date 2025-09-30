package com.code.engine.service;

import com.code.engine.model.KafkaConfig;
import java.util.List;
import java.util.Map;

public interface KafkaConfigService {
    List<KafkaConfig> findAll();
    KafkaConfig findById(Long id);
    KafkaConfig save(KafkaConfig config);
    void delete(Long id);
    boolean testConnection(Long id);
    List<String> getTopics(Long id);
    Map<String, Object> getTopicInfo(Long id, String topicName);
    List<Map<String, Object>> getMessages(Long id, String topicName, int count);
    void sendMessage(Long id, String topicName, String key, String message);
} 