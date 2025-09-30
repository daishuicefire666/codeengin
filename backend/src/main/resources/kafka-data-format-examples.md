# Kafka推送数据JSON格式说明

## 概述

定时任务执行时，会将数据库查询结果推送到Kafka。数据格式支持两种模式：
1. **原始数据格式** - 直接推送数据库查询结果
2. **自定义JSON格式** - 使用JSON模板转换后的数据

## 1. 原始数据格式（默认）

当未启用JSON格式转换时，系统会直接推送数据库查询结果。

### 示例数据
```json
{
  "id": 123,
  "name": "张三",
  "age": 25,
  "email": "zhangsan@example.com",
  "status": "active",
  "created_at": "2024-01-01T10:00:00"
}
```

### 特点
- 字段名与数据库列名一致
- 数据类型保持原始类型（数字、字符串、日期等）
- 每条数据库记录对应一条Kafka消息

## 2. 自定义JSON格式（启用转换）

当启用JSON格式转换时，系统会根据模板转换数据。

### 模板示例
```json
{
  "id": "${id}",
  "name": "${name}",
  "timestamp": "${timestamp()}",
  "data": {
    "value": "${age}",
    "status": "${status}"
  },
  "metadata": {
    "source": "database",
    "processed_at": "${dateFormat()}",
    "created_time": "${timestamp()}"
  }
}
```

### 转换后的数据
```json
{
  "id": "123",
  "name": "张三",
  "timestamp": "1704067200000",
  "data": {
    "value": "25",
    "status": "active"
  },
  "metadata": {
    "source": "database",
    "processed_at": "2024-01-01 10:00:00",
    "created_time": "1704067200000"
  }
}
```

## 3. 支持的时间戳函数

### 函数列表
| 函数 | 格式 | 返回值示例 | 说明 |
|------|------|------------|------|
| `timestamp()` | `${timestamp()}` | `1704067200000` | 13位毫秒时间戳 |
| `now()` | `${now()}` | `1704067200000` | 与timestamp()相同 |
| `date()` | `${date()}` | `2024-01-01T10:00:00` | ISO格式日期时间 |
| `dateFormat()` | `${dateFormat()}` | `2024-01-01 10:00:00` | 格式化日期时间 |

### 使用示例
```json
{
  "event_id": "${id}",
  "event_name": "${name}",
  "event_time": "${timestamp()}",
  "event_data": {
    "user_id": "${id}",
    "action": "${status}",
    "timestamp": "${timestamp()}"
  },
  "processing_info": {
    "processed_at": "${dateFormat()}",
    "source": "scheduled_task",
    "task_id": "task_123"
  }
}
```

## 4. 实际推送流程

### 执行步骤
1. **执行SQL查询** - 从数据库获取数据
2. **数据转换** - 根据模板转换数据（如果启用）
3. **推送到Kafka** - 发送到指定的Topic

### 代码逻辑
```java
// 执行SQL查询
List<Map<String, Object>> queryResult = previewSqlResult(task.getDbConfigId(), task.getSqlQuery());

// 发送结果到Kafka
for (Map<String, Object> row : queryResult) {
    String message;
    if (Boolean.TRUE.equals(task.isEnableJsonTransform()) && task.getJsonTransformTemplate() != null) {
        // 使用自定义JSON格式转换
        message = jsonTransformService.transformToJson(row, task.getJsonTransformTemplate());
    } else {
        // 使用原始数据格式
        message = objectMapper.writeValueAsString(row);
    }
    kafkaConfigService.sendMessage(task.getKafkaConfigId(), task.getKafkaTopic(), null, message);
}
```

## 5. 数据格式对比

### 原始格式 vs 自定义格式

**原始格式：**
```json
{
  "id": 123,
  "name": "张三",
  "age": 25,
  "status": "active"
}
```

**自定义格式：**
```json
{
  "event_id": "123",
  "event_name": "张三",
  "timestamp": "1704067200000",
  "data": {
    "age": "25",
    "status": "active"
  },
  "metadata": {
    "source": "database",
    "processed_at": "2024-01-01 10:00:00"
  }
}
```

## 6. 最佳实践

### 模板设计建议
1. **保持结构清晰** - 使用嵌套对象组织数据
2. **添加时间戳** - 使用 `${timestamp()}` 标记处理时间
3. **包含元数据** - 添加数据来源和处理信息
4. **字段映射** - 将数据库字段映射到业务字段

### 示例模板
```json
{
  "message_id": "${id}",
  "message_type": "user_data",
  "timestamp": "${timestamp()}",
  "payload": {
    "user_id": "${id}",
    "user_name": "${name}",
    "user_age": "${age}",
    "user_status": "${status}"
  },
  "metadata": {
    "source": "database",
    "table": "users",
    "processed_at": "${dateFormat()}",
    "version": "1.0"
  }
}
```

## 7. 错误处理

### 转换失败处理
- 如果JSON模板格式错误，系统会回退到原始数据格式
- 如果变量不存在，会使用空字符串替换
- 所有错误都会记录到日志中

### 日志记录
```java
logger.debug("使用JSON转换模板处理数据: {}", task.getId());
logger.error("JSON转换失败", e);
```

## 8. 性能考虑

### 批量处理
- 每条数据库记录对应一条Kafka消息
- 支持大量数据的批量推送
- 异步处理，不阻塞任务执行

### 内存使用
- 使用流式处理，避免内存溢出
- 及时释放数据库连接
- 合理设置Kafka生产者配置
