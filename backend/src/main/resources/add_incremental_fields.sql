-- 添加增量采集相关字段到scheduled_task表
ALTER TABLE scheduled_task
ADD COLUMN enable_incremental BOOLEAN DEFAULT FALSE,
ADD COLUMN incremental_field VARCHAR(255) NULL,
ADD COLUMN incremental_type VARCHAR(50) NULL,
ADD COLUMN last_incremental_value VARCHAR(500) NULL;
