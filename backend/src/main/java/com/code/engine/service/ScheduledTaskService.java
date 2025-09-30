package com.code.engine.service;

import com.code.engine.model.ScheduledTask;
import java.util.List;
import java.util.Map;

public interface ScheduledTaskService {
    List<ScheduledTask> findAll();
    ScheduledTask findById(Long id);
    ScheduledTask save(ScheduledTask task);
    void delete(Long id);
    void toggleTaskStatus(Long id, boolean enabled);
    void executeTaskNow(Long id);
    List<Map<String, Object>> previewSqlResult(Long dbConfigId, String sqlQuery);
    void refreshTaskSchedule();
} 