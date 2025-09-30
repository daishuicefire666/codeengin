package com.code.engine.repository;

import com.code.engine.model.KafkaPushMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KafkaPushMessageRepository extends JpaRepository<KafkaPushMessage, Long> {

    /**
     * 根据日志ID查询所有消息
     */
    List<KafkaPushMessage> findByLogIdOrderByMessageIndex(Long logId);

    /**
     * 根据日志ID删除所有消息
     */
    void deleteByLogId(Long logId);

    /**
     * 统计指定日志的消息数量
     */
    @Query("SELECT COUNT(m) FROM KafkaPushMessage m WHERE m.logId = :logId")
    long countByLogId(@Param("logId") Long logId);
}
