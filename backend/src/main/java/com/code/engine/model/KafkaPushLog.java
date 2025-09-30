package com.code.engine.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kafka_push_log")
public class KafkaPushLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long taskId;

    @Column(nullable = false)
    private String taskName;

    @Column(nullable = false)
    private Long dbConfigId;

    @Column(nullable = false)
    private String dbConfigName;

    @Column(nullable = false)
    private Long kafkaConfigId;

    @Column(nullable = false)
    private String kafkaConfigName;

    @Column(nullable = false)
    private String kafkaTopic;

    @Column(nullable = false)
    private LocalDateTime pushTime;

    @Column(nullable = false)
    private Integer messageCount;

    @Column
    private String messageSample;

    @Column
    private String status;

    @Column
    private String errorMessage;

    @Column
    private LocalDateTime createTime;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public Long getDbConfigId() {
        return dbConfigId;
    }

    public void setDbConfigId(Long dbConfigId) {
        this.dbConfigId = dbConfigId;
    }

    public String getDbConfigName() {
        return dbConfigName;
    }

    public void setDbConfigName(String dbConfigName) {
        this.dbConfigName = dbConfigName;
    }

    public Long getKafkaConfigId() {
        return kafkaConfigId;
    }

    public void setKafkaConfigId(Long kafkaConfigId) {
        this.kafkaConfigId = kafkaConfigId;
    }

    public String getKafkaConfigName() {
        return kafkaConfigName;
    }

    public void setKafkaConfigName(String kafkaConfigName) {
        this.kafkaConfigName = kafkaConfigName;
    }

    public String getKafkaTopic() {
        return kafkaTopic;
    }

    public void setKafkaTopic(String kafkaTopic) {
        this.kafkaTopic = kafkaTopic;
    }

    public LocalDateTime getPushTime() {
        return pushTime;
    }

    public void setPushTime(LocalDateTime pushTime) {
        this.pushTime = pushTime;
    }

    public Integer getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }

    public String getMessageSample() {
        return messageSample;
    }

    public void setMessageSample(String messageSample) {
        this.messageSample = messageSample;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
