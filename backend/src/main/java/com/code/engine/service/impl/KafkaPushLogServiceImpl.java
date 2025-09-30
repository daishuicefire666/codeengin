package com.code.engine.service.impl;

import com.code.engine.model.KafkaPushLog;
import com.code.engine.repository.KafkaPushLogRepository;
import com.code.engine.service.KafkaPushLogService;
import com.code.engine.service.KafkaPushMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class KafkaPushLogServiceImpl implements KafkaPushLogService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPushLogServiceImpl.class);
    private static final int MAX_RECORDS = 10000;

    @Autowired
    private KafkaPushLogRepository kafkaPushLogRepository;

    @Autowired
    private KafkaPushMessageService kafkaPushMessageService;

    @Override
    public void logKafkaPush(Long taskId, String taskName, Long dbConfigId, String dbConfigName,
                           Long kafkaConfigId, String kafkaConfigName, String kafkaTopic,
                           Integer messageCount, String messageSample, String status, String errorMessage) {
        logKafkaPush(taskId, taskName, dbConfigId, dbConfigName, kafkaConfigId, kafkaConfigName, 
                    kafkaTopic, messageCount, messageSample, status, errorMessage, null);
    }

    @Override
    public void logKafkaPush(Long taskId, String taskName, Long dbConfigId, String dbConfigName,
                           Long kafkaConfigId, String kafkaConfigName, String kafkaTopic,
                           Integer messageCount, String messageSample, String status, String errorMessage, 
                           List<String> messages) {
        try {
            KafkaPushLog log = new KafkaPushLog();
            log.setTaskId(taskId);
            log.setTaskName(taskName);
            log.setDbConfigId(dbConfigId);
            log.setDbConfigName(dbConfigName);
            log.setKafkaConfigId(kafkaConfigId);
            log.setKafkaConfigName(kafkaConfigName);
            log.setKafkaTopic(kafkaTopic);
            log.setPushTime(LocalDateTime.now());
            log.setMessageCount(messageCount);
            log.setMessageSample(messageSample);
            log.setStatus(status);
            log.setErrorMessage(errorMessage);
            log.setCreateTime(LocalDateTime.now());

            KafkaPushLog savedLog = kafkaPushLogRepository.save(log);
            logger.debug("Kafka推送日志记录成功: 任务ID={}, Topic={}, 消息数量={}", taskId, kafkaTopic, messageCount);

            // 保存详细消息列表
            if (messages != null && !messages.isEmpty()) {
                kafkaPushMessageService.saveMessages(savedLog.getId(), messages);
            }

            // 检查是否需要清理旧记录
            long totalRecords = kafkaPushLogRepository.countTotalRecords();
            if (totalRecords > MAX_RECORDS) {
                cleanupOldRecords(MAX_RECORDS);
            }
        } catch (Exception e) {
            logger.error("记录Kafka推送日志失败", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KafkaPushLog> getPushLogs(Pageable pageable) {
        return kafkaPushLogRepository.findAllByOrderByPushTimeDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KafkaPushLog> getPushLogsByTaskId(Long taskId) {
        return kafkaPushLogRepository.findByTaskIdOrderByPushTimeDesc(taskId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KafkaPushLog> getPushLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return kafkaPushLogRepository.findByPushTimeBetweenOrderByPushTimeDesc(startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KafkaPushLog> getPushLogsByStatus(String status) {
        return kafkaPushLogRepository.findByStatusOrderByPushTimeDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public KafkaPushLogStats getPushLogStats() {
        KafkaPushLogStats stats = new KafkaPushLogStats();
        
        long totalRecords = kafkaPushLogRepository.countTotalRecords();
        stats.setTotalRecords(totalRecords);
        
        // 统计成功和失败数量
        List<KafkaPushLog> successLogs = kafkaPushLogRepository.findByStatusOrderByPushTimeDesc("SUCCESS");
        List<KafkaPushLog> failureLogs = kafkaPushLogRepository.findByStatusOrderByPushTimeDesc("FAILED");
        
        stats.setSuccessCount(successLogs.size());
        stats.setFailureCount(failureLogs.size());
        
        // 获取最新和最旧的推送时间
        if (totalRecords > 0) {
            Page<KafkaPushLog> latestPage = kafkaPushLogRepository.findAllByOrderByPushTimeDesc(Pageable.ofSize(1));
            if (!latestPage.isEmpty()) {
                stats.setLatestPushTime(latestPage.getContent().get(0).getPushTime());
            }
            
            Page<KafkaPushLog> oldestPage = kafkaPushLogRepository.findAllByOrderByPushTimeDesc(Pageable.ofSize(1));
            if (!oldestPage.isEmpty()) {
                stats.setEarliestPushTime(oldestPage.getContent().get(0).getPushTime());
            }
        }
        
        return stats;
    }

    @Override
    public void cleanupOldRecords(int maxRecords) {
        try {
            long totalRecords = kafkaPushLogRepository.countTotalRecords();
            if (totalRecords > maxRecords) {
                int deleteCount = (int) (totalRecords - maxRecords);
                kafkaPushLogRepository.deleteOldestRecords(deleteCount);
                logger.info("清理Kafka推送日志: 删除了{}条旧记录，当前记录数: {}", deleteCount, maxRecords);
            }
        } catch (Exception e) {
            logger.error("清理Kafka推送日志失败", e);
        }
    }

    @Override
    public void deleteRecordsBefore(LocalDateTime beforeTime) {
        try {
            kafkaPushLogRepository.deleteByPushTimeBefore(beforeTime);
            logger.info("删除指定时间之前的Kafka推送日志: {}", beforeTime);
        } catch (Exception e) {
            logger.error("删除指定时间之前的Kafka推送日志失败", e);
        }
    }

    @Override
    public void deleteRecordsByTaskId(Long taskId) {
        try {
            kafkaPushLogRepository.deleteByTaskId(taskId);
            logger.info("删除任务相关的Kafka推送日志: 任务ID={}", taskId);
        } catch (Exception e) {
            logger.error("删除任务相关的Kafka推送日志失败: 任务ID={}", taskId, e);
        }
    }

    @Override
    public void deleteRecordsByDbConfigId(Long dbConfigId) {
        try {
            kafkaPushLogRepository.deleteByDbConfigId(dbConfigId);
            logger.info("删除数据库配置相关的Kafka推送日志: 配置ID={}", dbConfigId);
        } catch (Exception e) {
            logger.error("删除数据库配置相关的Kafka推送日志失败: 配置ID={}", dbConfigId, e);
        }
    }

    @Override
    public void deleteRecordsByKafkaConfigId(Long kafkaConfigId) {
        try {
            kafkaPushLogRepository.deleteByKafkaConfigId(kafkaConfigId);
            logger.info("删除Kafka配置相关的推送日志: 配置ID={}", kafkaConfigId);
        } catch (Exception e) {
            logger.error("删除Kafka配置相关的推送日志失败: 配置ID={}", kafkaConfigId, e);
        }
    }
}
