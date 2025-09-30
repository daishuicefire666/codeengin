package com.code.engine.service;

import java.util.List;
import java.util.Map;

public interface IncrementalQueryService {

    /**
     * 构建增量查询SQL
     * @param originalSql 原始SQL
     * @param incrementalField 增量字段
     * @param incrementalType 增量类型
     * @param lastValue 上次采集的值
     * @return 构建后的增量SQL
     */
    String buildIncrementalSql(String originalSql, String incrementalField, String incrementalType, String lastValue);

    /**
     * 执行增量查询
     * @param dbConfigId 数据库配置ID
     * @param originalSql 原始SQL
     * @param incrementalField 增量字段
     * @param incrementalType 增量类型
     * @param lastValue 上次采集的值
     * @return 查询结果
     */
    List<Map<String, Object>> executeIncrementalQuery(Long dbConfigId, String originalSql, 
                                                     String incrementalField, String incrementalType, String lastValue);

    /**
     * 获取增量字段的最大值
     * @param dbConfigId 数据库配置ID
     * @param originalSql 原始SQL
     * @param incrementalField 增量字段
     * @return 最大值
     */
    String getMaxIncrementalValue(Long dbConfigId, String originalSql, String incrementalField);
}
