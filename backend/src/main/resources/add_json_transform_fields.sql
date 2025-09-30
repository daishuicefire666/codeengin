-- 为定时任务表添加JSON格式转换相关字段
-- 执行时间: 2024-01-01

-- 添加JSON格式转换开关字段
ALTER TABLE scheduled_task 
ADD COLUMN enable_json_transform BOOLEAN DEFAULT FALSE COMMENT '是否启用JSON格式转换';

-- 添加JSON转换模板字段
ALTER TABLE scheduled_task 
ADD COLUMN json_transform_template TEXT COMMENT 'JSON转换模板，支持${字段名}变量替换';

-- 为新字段添加索引（可选）
-- CREATE INDEX idx_enable_json_transform ON scheduled_task(enable_json_transform);

-- 更新现有记录的默认值
UPDATE scheduled_task 
SET enable_json_transform = FALSE 
WHERE enable_json_transform IS NULL;

-- 添加注释
ALTER TABLE scheduled_task 
MODIFY COLUMN enable_json_transform BOOLEAN DEFAULT FALSE COMMENT '是否启用JSON格式转换';

ALTER TABLE scheduled_task 
MODIFY COLUMN json_transform_template TEXT COMMENT 'JSON转换模板，支持${字段名}变量替换，例如: {"id": "${id}", "name": "${name}"}';
