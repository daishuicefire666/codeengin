package com.code.engine.service.impl;

import com.code.engine.model.KafkaPushMessage;
import com.code.engine.repository.KafkaPushMessageRepository;
import com.code.engine.service.KafkaPushMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class KafkaPushMessageServiceImpl implements KafkaPushMessageService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaPushMessageServiceImpl.class);

    @Autowired
    private KafkaPushMessageRepository kafkaPushMessageRepository;

    @Override
    @Transactional
    public void saveMessages(Long logId, List<String> messages) {
        try {
            List<KafkaPushMessage> messageEntities = new ArrayList<>();
            for (int i = 0; i < messages.size(); i++) {
                KafkaPushMessage message = new KafkaPushMessage();
                message.setLogId(logId);
                message.setMessageIndex(i + 1);
                message.setMessageContent(messages.get(i));
                message.setCreateTime(LocalDateTime.now());
                messageEntities.add(message);
            }
            kafkaPushMessageRepository.saveAll(messageEntities);
            logger.info("保存Kafka推送消息成功，日志ID: {}, 消息数量: {}", logId, messages.size());
        } catch (Exception e) {
            logger.error("保存Kafka推送消息失败，日志ID: " + logId, e);
            throw e;
        }
    }

    @Override
    public List<KafkaPushMessage> getMessagesByLogId(Long logId) {
        try {
            List<KafkaPushMessage> messages = kafkaPushMessageRepository.findByLogIdOrderByMessageIndex(logId);
            logger.info("查询Kafka推送消息成功，日志ID: {}, 消息数量: {}", logId, messages.size());
            return messages;
        } catch (Exception e) {
            logger.error("查询Kafka推送消息失败，日志ID: " + logId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public void deleteMessagesByLogId(Long logId) {
        try {
            kafkaPushMessageRepository.deleteByLogId(logId);
            logger.info("删除Kafka推送消息成功，日志ID: {}", logId);
        } catch (Exception e) {
            logger.error("删除Kafka推送消息失败，日志ID: " + logId, e);
            throw e;
        }
    }
}
