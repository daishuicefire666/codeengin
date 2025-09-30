package com.code.engine.service;

import com.code.engine.model.KafkaPushLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface KafkaPushLogService {

    /**
     * 记录Kafka推送日志
     */
    void logKafkaPush(Long taskId, String taskName, Long dbConfigId, String dbConfigName,
                     Long kafkaConfigId, String kafkaConfigName, String kafkaTopic,
                     Integer messageCount, String messageSample, String status, String errorMessage);

    /**
     * 记录Kafka推送日志（包含详细消息列表）
     */
    void logKafkaPush(Long taskId, String taskName, Long dbConfigId, String dbConfigName,
                     Long kafkaConfigId, String kafkaConfigName, String kafkaTopic,
                     Integer messageCount, String messageSample, String status, String errorMessage, 
                     List<String> messages);

    /**
     * 分页查询推送日志
     */
    Page<KafkaPushLog> getPushLogs(Pageable pageable);

    /**
     * 根据任务ID查询推送日志
     */
    List<KafkaPushLog> getPushLogsByTaskId(Long taskId);

    /**
     * 根据时间范围查询推送日志
     */
    List<KafkaPushLog> getPushLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据状态查询推送日志
     */
    List<KafkaPushLog> getPushLogsByStatus(String status);

    /**
     * 获取推送日志统计信息
     */
    KafkaPushLogStats getPushLogStats();

    /**
     * 清理旧记录，保持数据库记录数不超过指定数量
     */
    void cleanupOldRecords(int maxRecords);

    /**
     * 删除指定时间之前的记录
     */
    void deleteRecordsBefore(LocalDateTime beforeTime);

    /**
     * 根据任务ID删除记录
     */
    void deleteRecordsByTaskId(Long taskId);

    /**
     * 根据数据库配置ID删除记录
     */
    void deleteRecordsByDbConfigId(Long dbConfigId);

    /**
     * 根据Kafka配置ID删除记录
     */
    void deleteRecordsByKafkaConfigId(Long kafkaConfigId);

    /**
     * 推送日志统计信息
     */
    class KafkaPushLogStats {
        private long totalRecords;
        private long successCount;
        private long failureCount;
        private LocalDateTime latestPushTime;
        private LocalDateTime earliestPushTime;

        // Getters and Setters
        public long getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(long totalRecords) {
            this.totalRecords = totalRecords;
        }

        public long getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(long successCount) {
            this.successCount = successCount;
        }

        public long getFailureCount() {
            return failureCount;
        }

        public void setFailureCount(long failureCount) {
            this.failureCount = failureCount;
        }

        public LocalDateTime getLatestPushTime() {
            return latestPushTime;
        }

        public void setLatestPushTime(LocalDateTime latestPushTime) {
            this.latestPushTime = latestPushTime;
        }

        public LocalDateTime getEarliestPushTime() {
            return earliestPushTime;
        }

        public void setEarliestPushTime(LocalDateTime earliestPushTime) {
            this.earliestPushTime = earliestPushTime;
        }
    }
}
