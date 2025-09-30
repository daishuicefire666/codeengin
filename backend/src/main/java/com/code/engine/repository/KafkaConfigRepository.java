package com.code.engine.repository;

import com.code.engine.model.KafkaConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KafkaConfigRepository extends JpaRepository<KafkaConfig, Long> {
} 