-- Kafka推送日志表
CREATE TABLE IF NOT EXISTS kafka_push_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '定时任务ID',
    task_name VARCHAR(255) NOT NULL COMMENT '定时任务名称',
    db_config_id BIGINT NOT NULL COMMENT '数据库配置ID',
    db_config_name VARCHAR(255) NOT NULL COMMENT '数据库配置名称',
    kafka_config_id BIGINT NOT NULL COMMENT 'Kafka配置ID',
    kafka_config_name VARCHAR(255) NOT NULL COMMENT 'Kafka配置名称',
    kafka_topic VARCHAR(255) NOT NULL COMMENT 'Kafka主题',
    push_time DATETIME NOT NULL COMMENT '推送时间',
    message_count INT NOT NULL COMMENT '推送消息数量',
    message_sample TEXT COMMENT '消息样本（前500字符）',
    status VARCHAR(50) NOT NULL COMMENT '推送状态：SUCCESS/FAILED',
    error_message TEXT COMMENT '错误信息',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_push_time (push_time),
    INDEX idx_status (status),
    INDEX idx_db_config_id (db_config_id),
    INDEX idx_kafka_config_id (kafka_config_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Kafka推送日志表';
