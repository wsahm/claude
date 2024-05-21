package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.MessageInfo;

import java.util.List;

public interface MessageService {
    // 发送消息
    void sendMessage(String receiverAccount, String messageContent);
    // 获取未读消息
    List<MessageInfo> getUnreadMessage(String receiverAccount);
    // 获取所有消息
    List<MessageInfo> getAllMessage(String receiverAccount);
    // 获取指定消息
    MessageInfo getMessageById(String messageId);
    // 标记为已读
    void markAsRead(String messageId);
    // 标记所有消息已读
    void markAllAsRead(String receiverAccount);
}
