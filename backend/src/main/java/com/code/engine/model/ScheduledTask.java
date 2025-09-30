package com.code.engine.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scheduled_task")
public class ScheduledTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String cronExpression;

    @Column(nullable = false)
    private Long dbConfigId;

    @Column(nullable = false)
    private String sqlQuery;

    @Column(nullable = false)
    private Long kafkaConfigId;

    @Column(nullable = false)
    private String kafkaTopic;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column
    private LocalDateTime lastExecution;

    @Column
    private LocalDateTime nextExecution;

    @Column
    private LocalDateTime createTime;

    @Column
    private LocalDateTime updateTime;

    @Column(columnDefinition = "TEXT")
    private String jsonTransformTemplate;

    @Column
    private Boolean enableJsonTransform = false;

    @Column
    private Boolean enableIncremental = false;

    @Column
    private String incrementalField;

    @Column
    private String incrementalType; // TIMESTAMP, AUTO_INCREMENT, CUSTOM

    @Column
    private String lastIncrementalValue;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public Long getDbConfigId() {
        return dbConfigId;
    }

    public void setDbConfigId(Long dbConfigId) {
        this.dbConfigId = dbConfigId;
    }

    public String getSqlQuery() {
        return sqlQuery;
    }

    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    public Long getKafkaConfigId() {
        return kafkaConfigId;
    }

    public void setKafkaConfigId(Long kafkaConfigId) {
        this.kafkaConfigId = kafkaConfigId;
    }

    public String getKafkaTopic() {
        return kafkaTopic;
    }

    public void setKafkaTopic(String kafkaTopic) {
        this.kafkaTopic = kafkaTopic;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getLastExecution() {
        return lastExecution;
    }

    public void setLastExecution(LocalDateTime lastExecution) {
        this.lastExecution = lastExecution;
    }

    public LocalDateTime getNextExecution() {
        return nextExecution;
    }

    public void setNextExecution(LocalDateTime nextExecution) {
        this.nextExecution = nextExecution;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getJsonTransformTemplate() {
        return jsonTransformTemplate;
    }

    public void setJsonTransformTemplate(String jsonTransformTemplate) {
        this.jsonTransformTemplate = jsonTransformTemplate;
    }

    public Boolean isEnableJsonTransform() {
        return enableJsonTransform;
    }

    public void setEnableJsonTransform(Boolean enableJsonTransform) {
        this.enableJsonTransform = enableJsonTransform;
    }

    public Boolean isEnableIncremental() {
        return enableIncremental;
    }

    public void setEnableIncremental(Boolean enableIncremental) {
        this.enableIncremental = enableIncremental;
    }

    public String getIncrementalField() {
        return incrementalField;
    }

    public void setIncrementalField(String incrementalField) {
        this.incrementalField = incrementalField;
    }

    public String getIncrementalType() {
        return incrementalType;
    }

    public void setIncrementalType(String incrementalType) {
        this.incrementalType = incrementalType;
    }

    public String getLastIncrementalValue() {
        return lastIncrementalValue;
    }

    public void setLastIncrementalValue(String lastIncrementalValue) {
        this.lastIncrementalValue = lastIncrementalValue;
    }
} 