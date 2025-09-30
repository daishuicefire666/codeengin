package com.code.engine.service;

import com.code.engine.model.KafkaPushMessage;

import java.util.List;

public interface KafkaPushMessageService {

    /**
     * 保存消息列表
     */
    void saveMessages(Long logId, List<String> messages);

    /**
     * 根据日志ID查询消息列表
     */
    List<KafkaPushMessage> getMessagesByLogId(Long logId);

    /**
     * 根据日志ID删除消息
     */
    void deleteMessagesByLogId(Long logId);
}
