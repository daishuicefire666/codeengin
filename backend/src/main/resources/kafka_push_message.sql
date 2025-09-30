-- 创建Kafka推送消息详情表
CREATE TABLE IF NOT EXISTS kafka_push_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    log_id BIGINT NOT NULL,
    message_index INT NOT NULL,
    message_content TEXT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_log_id (log_id),
    INDEX idx_message_index (message_index)
);
