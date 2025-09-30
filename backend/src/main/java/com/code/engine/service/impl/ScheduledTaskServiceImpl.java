package com.code.engine.service.impl;

import com.code.engine.model.DatabaseConfig;
import com.code.engine.model.KafkaConfig;
import com.code.engine.model.ScheduledTask;
import com.code.engine.repository.ScheduledTaskRepository;
import com.code.engine.service.DatabaseService;
import com.code.engine.service.KafkaConfigService;
import com.code.engine.service.ScheduledTaskService;
import com.code.engine.service.JsonTransformService;
import com.code.engine.service.KafkaPushLogService;
import com.code.engine.service.IncrementalQueryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import org.quartz.CronExpression;

@Service
@Transactional(rollbackFor = Exception.class)
public class ScheduledTaskServiceImpl implements ScheduledTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskServiceImpl.class);
    
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ScheduledTaskRepository taskRepository;

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private KafkaConfigService kafkaConfigService;

    @Autowired
    private Scheduler scheduler;
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private JsonTransformService jsonTransformService;
    
    @Autowired
    private KafkaPushLogService kafkaPushLogService;

    @Autowired
    private IncrementalQueryService incrementalQueryService;

    @PostConstruct
    public void init() {
        try {
            refreshTaskSchedule();
        } catch (Exception e) {
            logger.error("初始化定时任务失败", e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public ScheduledTask save(ScheduledTask task) {
        try {
            // 保存任务到数据库
            ScheduledTask savedTask = taskRepository.save(task);
            logger.info("保存定时任务成功: {}", savedTask.getId());
            
            // 如果任务是启用状态，则调度任务
            if (savedTask.isEnabled()) {
                scheduleTask(savedTask);
                logger.info("调度定时任务成功: {}", savedTask.getId());
            }
            
            return savedTask;
        } catch (Exception e) {
            logger.error("保存定时任务失败", e);
            throw new RuntimeException("保存定时任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduledTask> findAll() {
        try {
            List<ScheduledTask> tasks = taskRepository.findAll();
            logger.info("获取所有定时任务成功，共{}个任务", tasks.size());
            return tasks;
        } catch (Exception e) {
            logger.error("获取所有定时任务失败", e);
            throw new RuntimeException("获取所有定时任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ScheduledTask findById(Long id) {
        try {
            return taskRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("定时任务不存在: ID=" + id));
        } catch (Exception e) {
            logger.error("获取定时任务失败: " + id, e);
            throw new RuntimeException("获取定时任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        try {
            ScheduledTask task = findById(id);
            
            // 先从调度器中删除任务
            try {
                JobKey jobKey = JobKey.jobKey("task_" + id);
                scheduler.deleteJob(jobKey);
                logger.info("从调度器中删除任务成功: {}", id);
            } catch (SchedulerException e) {
                logger.warn("从调度器中删除任务失败: " + id, e);
            }
            
            // 从数据库中删除任务
            taskRepository.delete(task);
            logger.info("从数据库中删除任务成功: {}", id);
        } catch (Exception e) {
            logger.error("删除定时任务失败: " + id, e);
            throw new RuntimeException("删除定时任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void toggleTaskStatus(Long id, boolean enabled) {
        try {
            ScheduledTask task = findById(id);
            task.setEnabled(enabled);
            taskRepository.save(task);
            
            // 根据状态调度或取消任务
            if (enabled) {
                scheduleTask(task);
                logger.info("启用定时任务成功: {}", id);
            } else {
                try {
                    JobKey jobKey = JobKey.jobKey("task_" + id);
                    scheduler.deleteJob(jobKey);
                    logger.info("禁用定时任务成功: {}", id);
                } catch (SchedulerException e) {
                    logger.warn("禁用定时任务失败: " + id, e);
                    throw new RuntimeException("禁用定时任务失败: " + e.getMessage(), e);
                }
            }
        } catch (Exception e) {
            logger.error("切换定时任务状态失败: " + id, e);
            throw new RuntimeException("切换定时任务状态失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void executeTaskNow(Long id) {
        try {
            ScheduledTask task = findById(id);
            executeTask(task);
            logger.info("立即执行任务成功: {}", id);
        } catch (Exception e) {
            logger.error("立即执行任务失败: " + id, e);
            throw new RuntimeException("立即执行任务失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> previewSqlResult(Long dbConfigId, String sqlQuery) {
        try {
            // 获取数据库配置
            DatabaseConfig config = databaseService.getConfigById(dbConfigId);
            if (config == null) {
                logger.error("预览SQL结果失败: 数据库配置不存在, ID={}", dbConfigId);
                throw new RuntimeException("数据库配置不存在");
            }
            
            // 执行SQL查询
            List<Map<String, Object>> result = new ArrayList<>();
            
            try (Connection conn = getConnection(config)) {
                try (Statement stmt = conn.createStatement()) {
                    ResultSet rs = stmt.executeQuery(sqlQuery);
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        
                        for (int i = 1; i <= columnCount; i++) {
                            String columnName = metaData.getColumnName(i);
                            Object value = rs.getObject(i);
                            row.put(columnName, value);
                        }
                        
                        result.add(row);
                    }
                }
            }
            
            logger.info("预览SQL结果成功: {}, 返回{}条记录", dbConfigId, result.size());
            return result;
        } catch (Exception e) {
            logger.error("预览SQL结果失败", e);
            throw new RuntimeException("预览SQL结果失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void refreshTaskSchedule() {
        try {
            // 清除所有现有的调度任务
            try {
                scheduler.clear();
                logger.info("清除所有调度任务成功");
            } catch (SchedulerException e) {
                logger.error("清除所有调度任务失败", e);
                throw new RuntimeException("清除所有调度任务失败: " + e.getMessage(), e);
            }
            
            // 重新调度所有启用的任务
            List<ScheduledTask> tasks = taskRepository.findByEnabled(true);
            for (ScheduledTask task : tasks) {
                try {
                    scheduleTask(task);
                } catch (Exception e) {
                    logger.error("重新调度任务失败: " + task.getId(), e);
                }
            }
            
            logger.info("刷新任务调度成功，共重新调度{}个任务", tasks.size());
        } catch (Exception e) {
            logger.error("刷新任务调度失败", e);
            throw new RuntimeException("刷新任务调度失败: " + e.getMessage(), e);
        }
    }

    private void scheduleTask(ScheduledTask task) {
        try {
            JobKey jobKey = JobKey.jobKey("task_" + task.getId());
            
            // 先删除已存在的任务，避免标识符冲突
            try {
                if (scheduler.checkExists(jobKey)) {
                    scheduler.deleteJob(jobKey);
                    logger.info("删除已存在的任务: {}", task.getId());
                }
            } catch (SchedulerException e) {
                logger.warn("删除已存在任务失败: " + task.getId(), e);
            }
            
            JobDataMap jobDataMap = new JobDataMap();
            jobDataMap.put("taskId", task.getId());
            
            JobDetail jobDetail = JobBuilder.newJob(TaskJob.class)
                    .withIdentity("task_" + task.getId())
                    .usingJobData(jobDataMap)
                    .build();
            
            CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule(task.getCronExpression());
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("trigger_" + task.getId())
                    .withSchedule(scheduleBuilder)
                    .build();
            
            // 获取下次触发时间并更新任务
            java.util.Date nextFireTime = scheduler.scheduleJob(jobDetail, trigger);
            task.setNextExecution(LocalDateTime.ofInstant(
                nextFireTime.toInstant(), ZoneId.systemDefault()));
            taskRepository.save(task);
            
            logger.info("调度任务成功: {}, cron表达式: {}, 下次执行时间: {}", 
                task.getId(), task.getCronExpression(), task.getNextExecution());
        } catch (Exception e) {
            logger.error("调度任务失败: " + task.getId(), e);
            throw new RuntimeException("调度任务失败: " + e.getMessage(), e);
        }
    }

    public void executeTask(ScheduledTask task) {
        try {
            // 获取数据库配置
            DatabaseConfig dbConfig = databaseService.getConfigById(task.getDbConfigId());
            if (dbConfig == null) {
                logger.error("执行任务失败: 数据库配置不存在, ID={}", task.getDbConfigId());
                throw new RuntimeException("数据库配置不存在");
            }
            
            // 获取Kafka配置
            KafkaConfig kafkaConfig = kafkaConfigService.findById(task.getKafkaConfigId());
            if (kafkaConfig == null) {
                logger.error("执行任务失败: Kafka配置不存在, ID={}", task.getKafkaConfigId());
                throw new RuntimeException("Kafka配置不存在");
            }
            
            // 执行SQL查询（支持增量采集）
            List<Map<String, Object>> queryResult;
            if (Boolean.TRUE.equals(task.isEnableIncremental()) && task.getIncrementalField() != null) {
                // 执行增量查询
                queryResult = incrementalQueryService.executeIncrementalQuery(
                    task.getDbConfigId(), 
                    task.getSqlQuery(), 
                    task.getIncrementalField(), 
                    task.getIncrementalType(), 
                    task.getLastIncrementalValue()
                );
                logger.info("📊 增量采集模式 - 任务ID: {}, 增量字段: {}, 上次值: {}, 本次采集: {} 条", 
                    task.getId(), task.getIncrementalField(), task.getLastIncrementalValue(), queryResult.size());
            } else {
                // 执行全量查询
                queryResult = previewSqlResult(task.getDbConfigId(), task.getSqlQuery());
                logger.info("📊 全量采集模式 - 任务ID: {}, 本次采集: {} 条", task.getId(), queryResult.size());
            }
            
            // 发送结果到Kafka
            logger.info("🚀 开始推送数据到Kafka - 任务ID: {}, Topic: {}, 数据条数: {}", 
                task.getId(), task.getKafkaTopic(), queryResult.size());
            
            String messageSample = null;
            int successCount = 0;
            String errorMessage = null;
            List<String> allMessages = new ArrayList<>();
            
            try {
                for (Map<String, Object> row : queryResult) {
                    String message;
                    if (Boolean.TRUE.equals(task.isEnableJsonTransform()) && task.getJsonTransformTemplate() != null) {
                        // 使用自定义JSON格式转换
                        message = jsonTransformService.transformToJson(row, task.getJsonTransformTemplate());
                        logger.debug("📝 使用JSON转换模板处理数据: {}", task.getId());
                    } else {
                        // 使用原始数据格式
                        message = objectMapper.writeValueAsString(row);
                    }
                    
                    // 保存所有消息用于详细日志
                    allMessages.add(message);
                    
                    // 保存第一条消息作为样本
                    if (messageSample == null) {
                        messageSample = message.length() > 500 ? message.substring(0, 500) + "..." : message;
                    }
                    
                    kafkaConfigService.sendMessage(task.getKafkaConfigId(), task.getKafkaTopic(), null, message);
                    successCount++;
                }
                
                logger.info("✅ 数据推送完成 - 任务ID: {}, 成功推送: {} 条消息", task.getId(), successCount);
                
                // 更新增量采集的lastIncrementalValue
                if (Boolean.TRUE.equals(task.isEnableIncremental()) && task.getIncrementalField() != null && !queryResult.isEmpty()) {
                    String newLastValue = incrementalQueryService.getMaxIncrementalValue(
                        task.getDbConfigId(), task.getSqlQuery(), task.getIncrementalField());
                    if (newLastValue != null) {
                        task.setLastIncrementalValue(newLastValue);
                        taskRepository.save(task);
                        logger.info("🔄 更新增量采集值 - 任务ID: {}, 新值: {}", task.getId(), newLastValue);
                    }
                }
                
                // 记录推送成功日志
                kafkaPushLogService.logKafkaPush(
                    task.getId(),
                    task.getName(),
                    task.getDbConfigId(),
                    dbConfig.getName(),
                    task.getKafkaConfigId(),
                    kafkaConfig.getName(),
                    task.getKafkaTopic(),
                    successCount,
                    messageSample,
                    "SUCCESS",
                    null,
                    allMessages
                );
                
            } catch (Exception e) {
                errorMessage = e.getMessage();
                logger.error("❌ 数据推送失败 - 任务ID: {}, 错误: {}", task.getId(), errorMessage);
                
                // 记录推送失败日志
                kafkaPushLogService.logKafkaPush(
                    task.getId(),
                    task.getName(),
                    task.getDbConfigId(),
                    dbConfig.getName(),
                    task.getKafkaConfigId(),
                    kafkaConfig.getName(),
                    task.getKafkaTopic(),
                    successCount,
                    messageSample,
                    "FAILED",
                    errorMessage,
                    allMessages
                );
                
                throw e; // 重新抛出异常
            }
            
            // 更新任务的最后执行时间
            LocalDateTime now = LocalDateTime.now();
            task.setLastExecution(now);
            
            // 重新计算下次执行时间
            try {
                CronExpression cronExpression = new CronExpression(task.getCronExpression());
                java.util.Date nextDate = cronExpression.getNextValidTimeAfter(java.sql.Timestamp.valueOf(now));
                if (nextDate != null) {
                    task.setNextExecution(LocalDateTime.ofInstant(
                        nextDate.toInstant(), ZoneId.systemDefault()));
                }
            } catch (Exception e) {
                logger.warn("计算下次执行时间失败: {}", task.getId(), e);
            }
            
            taskRepository.save(task);
            
            logger.info("执行任务成功: {}, 发送{}条消息到Kafka主题: {}, 下次执行时间: {}", 
                task.getId(), queryResult.size(), task.getKafkaTopic(), task.getNextExecution());
        } catch (Exception e) {
            logger.error("执行任务失败: " + task.getId(), e);
            throw new RuntimeException("执行任务失败: " + e.getMessage(), e);
        }
    }

    private Connection getConnection(DatabaseConfig config) throws SQLException {
        try {
            String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC",
                    config.getHost(), config.getPort(), config.getDbName());
            
            Properties props = new Properties();
            props.setProperty("user", config.getUsername());
            props.setProperty("password", config.getPassword());
            
            Connection conn = DriverManager.getConnection(url, props);
            logger.debug("数据库连接成功: {}@{}:{}/{}", 
                config.getUsername(), config.getHost(), config.getPort(), config.getDbName());
            return conn;
        } catch (SQLException e) {
            logger.error("数据库连接失败: " + config.getName(), e);
            throw new SQLException("数据库连接失败: " + e.getMessage(), e);
        }
    }

    @org.springframework.stereotype.Component
    public static class TaskJob implements Job {
        private static final Logger logger = LoggerFactory.getLogger(TaskJob.class);
        
        @Autowired
        private ScheduledTaskService taskService;
        
        @Override
        public void execute(JobExecutionContext context) throws JobExecutionException {
            try {
                JobDataMap dataMap = context.getJobDetail().getJobDataMap();
                Long taskId = dataMap.getLong("taskId");
                
                logger.info("开始执行定时任务: {}", taskId);
                
                // 获取任务并执行
                ScheduledTask task = taskService.findById(taskId);
                if (task != null && task.isEnabled()) {
                    ((ScheduledTaskServiceImpl) taskService).executeTask(task);
                    
                    // 记录执行时间和下次执行时间
                    logger.info("任务执行完成: {}, 最后执行时间: {}, 下次执行时间: {}", 
                        taskId, task.getLastExecution(), task.getNextExecution());
                } else {
                    logger.warn("任务不存在或已禁用: {}", taskId);
                }
            } catch (Exception e) {
                logger.error("执行定时任务失败", e);
                throw new JobExecutionException("执行定时任务失败: " + e.getMessage(), e);
            }
        }
    }
} 