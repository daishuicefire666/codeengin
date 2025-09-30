package com.code.engine.service.impl;

import com.code.engine.model.KafkaConfig;
import com.code.engine.repository.KafkaConfigRepository;
import com.code.engine.service.KafkaConfigService;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.TopicPartitionInfo;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
public class KafkaConfigServiceImpl implements KafkaConfigService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConfigServiceImpl.class);

    @Autowired
    private KafkaConfigRepository kafkaConfigRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public KafkaConfig save(KafkaConfig config) {
        try {
            KafkaConfig savedConfig = kafkaConfigRepository.save(config);
            logger.info("保存Kafka配置成功: {}", savedConfig.getId());
            return savedConfig;
        } catch (Exception e) {
            logger.error("保存Kafka配置失败", e);
            throw new RuntimeException("保存Kafka配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<KafkaConfig> findAll() {
        try {
            List<KafkaConfig> configs = kafkaConfigRepository.findAll();
            logger.info("获取所有Kafka配置成功，共{}个配置", configs.size());
            return configs;
        } catch (Exception e) {
            logger.error("获取所有Kafka配置失败", e);
            throw new RuntimeException("获取所有Kafka配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public KafkaConfig findById(Long id) {
        try {
            return kafkaConfigRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Kafka配置不存在: ID=" + id));
        } catch (Exception e) {
            logger.error("获取Kafka配置失败: " + id, e);
            throw new RuntimeException("获取Kafka配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        try {
            kafkaConfigRepository.deleteById(id);
            logger.info("删除Kafka配置成功: {}", id);
        } catch (Exception e) {
            logger.error("删除Kafka配置失败: " + id, e);
            throw new RuntimeException("删除Kafka配置失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean testConnection(Long configId) {
        KafkaConfig config = findById(configId);
        Properties props = getAdminProperties(config);
        
        try (AdminClient adminClient = AdminClient.create(props)) {
            // 尝试列出主题，如果成功则表示连接正常
            adminClient.listTopics().names().get();
            logger.info("测试Kafka连接成功: {}", configId);
            return true;
        } catch (Exception e) {
            logger.error("测试Kafka连接失败: " + configId, e);
            return false;
        }
    }

    @Override
    public List<String> getTopics(Long configId) {
        KafkaConfig config = findById(configId);
        Properties props = getAdminProperties(config);
        
        try (AdminClient adminClient = AdminClient.create(props)) {
            List<String> topics = adminClient.listTopics().names().get()
                    .stream().collect(Collectors.toList());
            logger.info("获取Kafka主题列表成功: {}, 共{}个主题", configId, topics.size());
            return topics;
        } catch (Exception e) {
            logger.error("获取Kafka主题列表失败: " + configId, e);
            throw new RuntimeException("获取Kafka主题列表失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getTopicInfo(Long configId, String topicName) {
        KafkaConfig config = findById(configId);
        Properties props = getAdminProperties(config);
        Map<String, Object> topicInfo = new HashMap<>();
        
        try (AdminClient adminClient = AdminClient.create(props)) {
            // 获取主题详情
            DescribeTopicsResult topicsResult = adminClient.describeTopics(Collections.singletonList(topicName));
            TopicDescription topicDescription = topicsResult.all().get().get(topicName);
            
            // 获取主题配置
            ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, topicName);
            DescribeConfigsResult configsResult = adminClient.describeConfigs(Collections.singletonList(resource));
            Config topicConfig = configsResult.all().get().get(resource);
            
            // 构建返回结果
            topicInfo.put("name", topicName);
            topicInfo.put("partitions", topicDescription.partitions().size());
            
            Map<String, String> configs = new HashMap<>();
            topicConfig.entries().forEach(entry -> configs.put(entry.name(), entry.value()));
            topicInfo.put("configs", configs);
            
            logger.info("获取Kafka主题信息成功: {}.{}", configId, topicName);
            return topicInfo;
        } catch (Exception e) {
            logger.error("获取Kafka主题信息失败: " + configId + "." + topicName, e);
            throw new RuntimeException("获取Kafka主题信息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> getMessages(Long configId, String topicName, int count) {
        KafkaConfig config = findById(configId);
        Properties props = getConsumerProperties(config);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "code-engine-consumer-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        
        List<Map<String, Object>> messages = new ArrayList<>();
        
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            // 获取主题的所有分区
            AdminClient adminClient = AdminClient.create(getAdminProperties(config));
            DescribeTopicsResult topicsResult = adminClient.describeTopics(Collections.singletonList(topicName));
            TopicDescription topicDescription = topicsResult.all().get().get(topicName);
            
            // 为每个分区分配指定的位置
            List<TopicPartition> partitions = new ArrayList<>();
            topicDescription.partitions().forEach(partitionInfo -> {
                partitions.add(new TopicPartition(topicName, partitionInfo.partition()));
            });
            
            consumer.assign(partitions);
            
            // 将每个分区的位置设置为最新位置减去指定数量
            Map<TopicPartition, Long> endOffsets = consumer.endOffsets(partitions);
            for (TopicPartition partition : partitions) {
                long endOffset = endOffsets.get(partition);
                long startOffset = Math.max(0, endOffset - count);
                consumer.seek(partition, startOffset);
            }
            
            // 拉取消息
            int remainingCount = count;
            while (remainingCount > 0) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                if (records.isEmpty()) {
                    break;
                }
                
                for (ConsumerRecord<String, String> record : records) {
                    Map<String, Object> message = new HashMap<>();
                    message.put("partition", record.partition());
                    message.put("offset", record.offset());
                    message.put("key", record.key());
                    message.put("value", record.value());
                    message.put("timestamp", record.timestamp());
                    messages.add(message);
                    
                    remainingCount--;
                    if (remainingCount <= 0) {
                        break;
                    }
                }
            }
            
            adminClient.close();
            logger.info("获取Kafka消息成功: {}.{}, 共{}条消息", configId, topicName, messages.size());
            return messages;
        } catch (Exception e) {
            logger.error("获取Kafka消息失败: " + configId + "." + topicName, e);
            throw new RuntimeException("获取Kafka消息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void sendMessage(Long configId, String topicName, String key, String message) {
        KafkaConfig config = findById(configId);
        Properties props = getProducerProperties(config);
        
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            ProducerRecord<String, String> record = new ProducerRecord<>(topicName, key, message);
            producer.send(record).get();
            
            // 打印推送成功信息
            logger.info("✅ Kafka消息推送成功 - 配置ID: {}, Topic: {}, Key: {}, 消息长度: {} 字符", 
                configId, topicName, key, message.length());
            
            // 打印消息内容（JSON格式）
            try {
                // 尝试格式化JSON
                ObjectMapper objectMapper = new ObjectMapper();
                Object jsonObject = objectMapper.readValue(message, Object.class);
                String formattedJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
                logger.info("📄 推送消息内容:\n{}", formattedJson);
            } catch (Exception jsonException) {
                // 如果不是JSON格式，直接打印原始消息
                logger.info("📄 推送消息内容: {}", message);
            }
            
        } catch (Exception e) {
            logger.error("❌ Kafka消息推送失败 - 配置ID: {}, Topic: {}, Key: {}, 错误: {}", 
                configId, topicName, key, e.getMessage());
            throw new RuntimeException("发送Kafka消息失败: " + e.getMessage(), e);
        }
    }

    private Properties getAdminProperties(KafkaConfig config) {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        
        // 添加安全配置
        if (config.getSecurityProtocol() != null && !config.getSecurityProtocol().isEmpty()) {
            props.put("security.protocol", config.getSecurityProtocol());
        }
        
        if (config.getSaslMechanism() != null && !config.getSaslMechanism().isEmpty()) {
            props.put("sasl.mechanism", config.getSaslMechanism());
        }
        
        if (config.getSaslJaasConfig() != null && !config.getSaslJaasConfig().isEmpty()) {
            props.put("sasl.jaas.config", config.getSaslJaasConfig());
        }
        
        return props;
    }

    private Properties getProducerProperties(KafkaConfig config) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        
        // 添加安全配置
        if (config.getSecurityProtocol() != null && !config.getSecurityProtocol().isEmpty()) {
            props.put("security.protocol", config.getSecurityProtocol());
        }
        
        if (config.getSaslMechanism() != null && !config.getSaslMechanism().isEmpty()) {
            props.put("sasl.mechanism", config.getSaslMechanism());
        }
        
        if (config.getSaslJaasConfig() != null && !config.getSaslJaasConfig().isEmpty()) {
            props.put("sasl.jaas.config", config.getSaslJaasConfig());
        }
        
        return props;
    }

    private Properties getConsumerProperties(KafkaConfig config) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        
        // 添加安全配置
        if (config.getSecurityProtocol() != null && !config.getSecurityProtocol().isEmpty()) {
            props.put("security.protocol", config.getSecurityProtocol());
        }
        
        if (config.getSaslMechanism() != null && !config.getSaslMechanism().isEmpty()) {
            props.put("sasl.mechanism", config.getSaslMechanism());
        }
        
        if (config.getSaslJaasConfig() != null && !config.getSaslJaasConfig().isEmpty()) {
            props.put("sasl.jaas.config", config.getSaslJaasConfig());
        }
        
        return props;
    }
} 