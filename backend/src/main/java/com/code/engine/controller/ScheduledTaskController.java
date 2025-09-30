package com.code.engine.controller;

import com.code.engine.model.ScheduledTask;
import com.code.engine.service.ScheduledTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class ScheduledTaskController {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskController.class);

    @Autowired
    private ScheduledTaskService taskService;

    @GetMapping
    public ResponseEntity<?> getAllTasks() {
        try {
            List<ScheduledTask> tasks = taskService.findAll();
            logger.info("获取所有任务成功，共{}个任务", tasks.size());
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            logger.error("获取所有任务失败", e);
            return createErrorResponse("获取任务列表失败", e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Long id) {
        try {
            ScheduledTask task = taskService.findById(id);
            if (task == null) {
                logger.warn("未找到ID为{}的任务", id);
                return ResponseEntity.notFound().build();
            }
            logger.info("获取任务成功: {}", id);
            return ResponseEntity.ok(task);
        } catch (Exception e) {
            logger.error("获取任务失败: " + id, e);
            return createErrorResponse("获取任务详情失败", e);
        }
    }

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody ScheduledTask task) {
        try {
            ScheduledTask savedTask = taskService.save(task);
            logger.info("创建任务成功: {}", savedTask.getId());
            return ResponseEntity.ok(savedTask);
        } catch (Exception e) {
            logger.error("创建任务失败", e);
            return createErrorResponse("创建任务失败", e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody ScheduledTask task) {
        try {
            task.setId(id);
            ScheduledTask updatedTask = taskService.save(task);
            logger.info("更新任务成功: {}", id);
            return ResponseEntity.ok(updatedTask);
        } catch (Exception e) {
            logger.error("更新任务失败: " + id, e);
            return createErrorResponse("更新任务失败", e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            taskService.delete(id);
            logger.info("删除任务成功: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("删除任务失败: " + id, e);
            return createErrorResponse("删除任务失败", e);
        }
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<?> toggleTaskStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        try {
            taskService.toggleTaskStatus(id, enabled);
            logger.info("切换任务状态成功: {}, 状态: {}", id, enabled ? "启用" : "禁用");
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("切换任务状态失败: " + id, e);
            return createErrorResponse("切换任务状态失败", e);
        }
    }

    @PostMapping("/{id}/execute")
    public ResponseEntity<?> executeTaskNow(@PathVariable Long id) {
        try {
            taskService.executeTaskNow(id);
            logger.info("立即执行任务成功: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("立即执行任务失败: " + id, e);
            return createErrorResponse("立即执行任务失败", e);
        }
    }

    @PostMapping("/preview")
    public ResponseEntity<?> previewSqlResult(
            @RequestParam Long dbConfigId,
            @RequestParam String sqlQuery) {
        try {
            List<Map<String, Object>> results = taskService.previewSqlResult(dbConfigId, sqlQuery);
            logger.info("预览SQL结果成功，返回{}条记录", results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("预览SQL结果失败", e);
            return createErrorResponse("预览SQL结果失败", e);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshTaskSchedule() {
        try {
            taskService.refreshTaskSchedule();
            logger.info("刷新任务调度成功");
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("刷新任务调度失败", e);
            return createErrorResponse("刷新任务调度失败", e);
        }
    }
    
    private ResponseEntity<Map<String, String>> createErrorResponse(String message, Exception e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", message);
        errorResponse.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
} 