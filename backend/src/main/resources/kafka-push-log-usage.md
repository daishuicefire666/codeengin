# Kafka推送日志功能使用说明

## 功能概述

Kafka推送日志功能用于记录每次数据推送的详细信息，包括：
- 推送时间
- 数据来源（数据库配置）
- 推送目标（Kafka配置和Topic）
- 推送结果（成功/失败）
- 消息数量和样本
- 错误信息（如果失败）

## 数据表结构

### kafka_push_log 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| task_id | BIGINT | 定时任务ID |
| task_name | VARCHAR(255) | 定时任务名称 |
| db_config_id | BIGINT | 数据库配置ID |
| db_config_name | VARCHAR(255) | 数据库配置名称 |
| kafka_config_id | BIGINT | Kafka配置ID |
| kafka_config_name | VARCHAR(255) | Kafka配置名称 |
| kafka_topic | VARCHAR(255) | Kafka主题 |
| push_time | DATETIME | 推送时间 |
| message_count | INT | 推送消息数量 |
| message_sample | TEXT | 消息样本（前500字符） |
| status | VARCHAR(50) | 推送状态：SUCCESS/FAILED |
| error_message | TEXT | 错误信息 |
| create_time | DATETIME | 创建时间 |

## API接口

### 1. 分页查询推送日志

```
GET /api/kafka-logs?page=0&size=20
```

**参数：**
- page: 页码（默认0）
- size: 每页大小（默认20）

**响应：**
```json
{
  "content": [
    {
      "id": 1,
      "taskId": 1,
      "taskName": "用户数据同步",
      "dbConfigId": 1,
      "dbConfigName": "主数据库",
      "kafkaConfigId": 1,
      "kafkaConfigName": "生产环境Kafka",
      "kafkaTopic": "user_data",
      "pushTime": "2024-01-01T10:00:00",
      "messageCount": 5,
      "messageSample": "{\"id\":123,\"name\":\"张三\"...}",
      "status": "SUCCESS",
      "errorMessage": null,
      "createTime": "2024-01-01T10:00:00"
    }
  ],
  "totalElements": 100,
  "totalPages": 5,
  "size": 20,
  "number": 0
}
```

### 2. 根据任务ID查询推送日志

```
GET /api/kafka-logs/task/{taskId}
```

### 3. 根据时间范围查询推送日志

```
GET /api/kafka-logs/time-range?startTime=2024-01-01T00:00:00&endTime=2024-01-02T00:00:00
```

### 4. 根据状态查询推送日志

```
GET /api/kafka-logs/status/SUCCESS
GET /api/kafka-logs/status/FAILED
```

### 5. 获取推送日志统计信息

```
GET /api/kafka-logs/stats
```

**响应：**
```json
{
  "totalRecords": 1000,
  "successCount": 950,
  "failureCount": 50,
  "latestPushTime": "2024-01-01T10:00:00",
  "earliestPushTime": "2024-01-01T09:00:00"
}
```

### 6. 手动清理旧记录

```
POST /api/kafka-logs/cleanup?maxRecords=10000
```

### 7. 删除指定时间之前的记录

```
DELETE /api/kafka-logs/before?beforeTime=2024-01-01T00:00:00
```

### 8. 根据任务ID删除记录

```
DELETE /api/kafka-logs/task/{taskId}
```

### 9. 根据数据库配置ID删除记录

```
DELETE /api/kafka-logs/db-config/{dbConfigId}
```

### 10. 根据Kafka配置ID删除记录

```
DELETE /api/kafka-logs/kafka-config/{kafkaConfigId}
```

## 自动清理机制

### 自动清理规则

1. **记录数量限制**：当记录数超过10,000条时，自动删除最旧的记录
2. **清理时机**：每次记录新日志后检查记录数量
3. **清理策略**：删除最旧的记录，保持记录数在10,000条以内

### 清理逻辑

```java
// 检查是否需要清理旧记录
long totalRecords = kafkaPushLogRepository.countTotalRecords();
if (totalRecords > MAX_RECORDS) {
    cleanupOldRecords(MAX_RECORDS);
}
```

## 使用场景

### 1. 数据溯源
- 追踪数据从哪个数据库推送到哪个Kafka Topic
- 查看推送时间和消息内容
- 分析数据流向

### 2. 问题排查
- 查看推送失败的原因
- 分析错误信息
- 定位问题所在

### 3. 性能监控
- 统计推送成功率
- 分析推送频率
- 监控消息数量

### 4. 合规审计
- 记录数据操作历史
- 满足审计要求
- 数据治理

## 日志记录示例

### 成功推送日志
```
2024-01-01 10:00:00 [main] INFO  c.c.e.s.i.ScheduledTaskServiceImpl - 🚀 开始推送数据到Kafka - 任务ID: 1, Topic: user_data, 数据条数: 5
2024-01-01 10:00:00 [main] INFO  c.c.e.s.i.KafkaConfigServiceImpl - ✅ Kafka消息推送成功 - 配置ID: 1, Topic: user_data, Key: null, 消息长度: 156 字符
2024-01-01 10:00:00 [main] INFO  c.c.e.s.i.ScheduledTaskServiceImpl - ✅ 数据推送完成 - 任务ID: 1, 成功推送: 5 条消息
```

### 失败推送日志
```
2024-01-01 10:00:00 [main] INFO  c.c.e.s.i.ScheduledTaskServiceImpl - 🚀 开始推送数据到Kafka - 任务ID: 1, Topic: user_data, 数据条数: 5
2024-01-01 10:00:00 [main] ERROR c.c.e.s.i.ScheduledTaskServiceImpl - ❌ 数据推送失败 - 任务ID: 1, 错误: Connection refused
```

## 注意事项

1. **存储空间**：日志记录会占用数据库存储空间，建议定期清理
2. **性能影响**：大量日志记录可能影响性能，已优化为异步记录
3. **数据安全**：消息样本只保存前500字符，避免敏感信息泄露
4. **自动清理**：系统会自动清理超过10,000条的记录，无需手动干预

## 配置说明

### 最大记录数配置
在 `KafkaPushLogServiceImpl` 中：
```java
private static final int MAX_RECORDS = 10000;
```

### 消息样本长度限制
在 `ScheduledTaskServiceImpl` 中：
```java
messageSample = message.length() > 500 ? message.substring(0, 500) + "..." : message;
```

## 扩展功能

### 1. 添加更多查询条件
- 根据Topic查询
- 根据消息数量范围查询
- 组合条件查询

### 2. 导出功能
- 导出日志到Excel
- 导出日志到CSV
- 生成统计报告

### 3. 告警功能
- 推送失败告警
- 推送频率异常告警
- 存储空间告警

### 4. 可视化展示
- 推送成功率图表
- 推送时间分布图
- 错误类型统计图
