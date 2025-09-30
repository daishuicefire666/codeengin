package com.code.engine.repository;

import com.code.engine.model.KafkaPushLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface KafkaPushLogRepository extends JpaRepository<KafkaPushLog, Long> {

    /**
     * 分页查询推送日志
     */
    Page<KafkaPushLog> findAllByOrderByPushTimeDesc(Pageable pageable);

    /**
     * 根据任务ID查询推送日志
     */
    List<KafkaPushLog> findByTaskIdOrderByPushTimeDesc(Long taskId);

    /**
     * 根据时间范围查询推送日志
     */
    List<KafkaPushLog> findByPushTimeBetweenOrderByPushTimeDesc(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据状态查询推送日志
     */
    List<KafkaPushLog> findByStatusOrderByPushTimeDesc(String status);

    /**
     * 统计总记录数
     */
    @Query("SELECT COUNT(k) FROM KafkaPushLog k")
    long countTotalRecords();

    /**
     * 删除最旧的记录，保留指定数量的记录
     */
    @Modifying
    @Query(value = "DELETE FROM kafka_push_log WHERE id IN (" +
            "SELECT id FROM (" +
            "SELECT id FROM kafka_push_log ORDER BY push_time ASC LIMIT :deleteCount" +
            ") AS temp)", nativeQuery = true)
    void deleteOldestRecords(@Param("deleteCount") int deleteCount);

    /**
     * 删除指定时间之前的记录
     */
    @Modifying
    @Query("DELETE FROM KafkaPushLog k WHERE k.pushTime < :beforeTime")
    void deleteByPushTimeBefore(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 根据任务ID删除记录
     */
    @Modifying
    void deleteByTaskId(Long taskId);

    /**
     * 根据数据库配置ID删除记录
     */
    @Modifying
    void deleteByDbConfigId(Long dbConfigId);

    /**
     * 根据Kafka配置ID删除记录
     */
    @Modifying
    void deleteByKafkaConfigId(Long kafkaConfigId);
}
