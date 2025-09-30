package com.code.engine.controller;

import com.code.engine.model.KafkaPushLog;
import com.code.engine.model.KafkaPushMessage;
import com.code.engine.service.KafkaPushLogService;
import com.code.engine.service.KafkaPushMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kafka-logs")
@CrossOrigin(origins = "*")
public class KafkaPushLogController {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPushLogController.class);

    @Autowired
    private KafkaPushLogService kafkaPushLogService;

    @Autowired
    private KafkaPushMessageService kafkaPushMessageService;

    /**
     * 分页查询推送日志
     */
    @GetMapping
    public ResponseEntity<?> getPushLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<KafkaPushLog> logs = kafkaPushLogService.getPushLogs(pageable);
            logger.info("查询Kafka推送日志成功，页码: {}, 大小: {}, 总记录数: {}", page, size, logs.getTotalElements());
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            logger.error("查询Kafka推送日志失败", e);
            return createErrorResponse("查询Kafka推送日志失败", e);
        }
    }

    /**
     * 根据任务ID查询推送日志
     */
    @GetMapping("/task/{taskId}")
    public ResponseEntity<?> getPushLogsByTaskId(@PathVariable Long taskId) {
        try {
            List<KafkaPushLog> logs = kafkaPushLogService.getPushLogsByTaskId(taskId);
            logger.info("根据任务ID查询Kafka推送日志成功: {}, 记录数: {}", taskId, logs.size());
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            logger.error("根据任务ID查询Kafka推送日志失败: " + taskId, e);
            return createErrorResponse("根据任务ID查询Kafka推送日志失败", e);
        }
    }

    /**
     * 根据时间范围查询推送日志
     */
    @GetMapping("/time-range")
    public ResponseEntity<?> getPushLogsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        try {
            List<KafkaPushLog> logs = kafkaPushLogService.getPushLogsByTimeRange(startTime, endTime);
            logger.info("根据时间范围查询Kafka推送日志成功: {} - {}, 记录数: {}", startTime, endTime, logs.size());
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            logger.error("根据时间范围查询Kafka推送日志失败: {} - {}", startTime, endTime, e);
            return createErrorResponse("根据时间范围查询Kafka推送日志失败", e);
        }
    }

    /**
     * 根据状态查询推送日志
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getPushLogsByStatus(@PathVariable String status) {
        try {
            List<KafkaPushLog> logs = kafkaPushLogService.getPushLogsByStatus(status);
            logger.info("根据状态查询Kafka推送日志成功: {}, 记录数: {}", status, logs.size());
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            logger.error("根据状态查询Kafka推送日志失败: " + status, e);
            return createErrorResponse("根据状态查询Kafka推送日志失败", e);
        }
    }

    /**
     * 获取推送日志统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getPushLogStats() {
        try {
            KafkaPushLogService.KafkaPushLogStats stats = kafkaPushLogService.getPushLogStats();
            logger.info("获取Kafka推送日志统计信息成功");
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("获取Kafka推送日志统计信息失败", e);
            return createErrorResponse("获取Kafka推送日志统计信息失败", e);
        }
    }

    /**
     * 手动清理旧记录
     */
    @PostMapping("/cleanup")
    public ResponseEntity<?> cleanupOldRecords(@RequestParam(defaultValue = "10000") int maxRecords) {
        try {
            kafkaPushLogService.cleanupOldRecords(maxRecords);
            logger.info("手动清理Kafka推送日志成功，最大记录数: {}", maxRecords);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("手动清理Kafka推送日志失败", e);
            return createErrorResponse("手动清理Kafka推送日志失败", e);
        }
    }

    /**
     * 删除指定时间之前的记录
     */
    @DeleteMapping("/before")
    public ResponseEntity<?> deleteRecordsBefore(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beforeTime) {
        try {
            kafkaPushLogService.deleteRecordsBefore(beforeTime);
            logger.info("删除指定时间之前的Kafka推送日志成功: {}", beforeTime);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除指定时间之前的Kafka推送日志失败: " + beforeTime, e);
            return createErrorResponse("删除指定时间之前的Kafka推送日志失败", e);
        }
    }

    /**
     * 根据任务ID删除记录
     */
    @DeleteMapping("/task/{taskId}")
    public ResponseEntity<?> deleteRecordsByTaskId(@PathVariable Long taskId) {
        try {
            kafkaPushLogService.deleteRecordsByTaskId(taskId);
            logger.info("删除任务相关的Kafka推送日志成功: 任务ID={}", taskId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除任务相关的Kafka推送日志失败: 任务ID=" + taskId, e);
            return createErrorResponse("删除任务相关的Kafka推送日志失败", e);
        }
    }

    /**
     * 根据数据库配置ID删除记录
     */
    @DeleteMapping("/db-config/{dbConfigId}")
    public ResponseEntity<?> deleteRecordsByDbConfigId(@PathVariable Long dbConfigId) {
        try {
            kafkaPushLogService.deleteRecordsByDbConfigId(dbConfigId);
            logger.info("删除数据库配置相关的Kafka推送日志成功: 配置ID={}", dbConfigId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除数据库配置相关的Kafka推送日志失败: 配置ID=" + dbConfigId, e);
            return createErrorResponse("删除数据库配置相关的Kafka推送日志失败", e);
        }
    }

    /**
     * 根据Kafka配置ID删除记录
     */
    @DeleteMapping("/kafka-config/{kafkaConfigId}")
    public ResponseEntity<?> deleteRecordsByKafkaConfigId(@PathVariable Long kafkaConfigId) {
        try {
            kafkaPushLogService.deleteRecordsByKafkaConfigId(kafkaConfigId);
            logger.info("删除Kafka配置相关的推送日志成功: 配置ID={}", kafkaConfigId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除Kafka配置相关的推送日志失败: 配置ID=" + kafkaConfigId, e);
            return createErrorResponse("删除Kafka配置相关的推送日志失败", e);
        }
    }

    /**
     * 根据日志ID获取详细消息列表
     */
    @GetMapping("/{logId}/messages")
    public ResponseEntity<?> getMessagesByLogId(@PathVariable Long logId) {
        try {
            List<KafkaPushMessage> messages = kafkaPushMessageService.getMessagesByLogId(logId);
            logger.info("获取日志详细消息成功: 日志ID={}, 消息数量={}", logId, messages.size());
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("获取日志详细消息失败: 日志ID=" + logId, e);
            return createErrorResponse("获取日志详细消息失败", e);
        }
    }

    private ResponseEntity<Map<String, String>> createErrorResponse(String message, Exception e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", message);
        errorResponse.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
