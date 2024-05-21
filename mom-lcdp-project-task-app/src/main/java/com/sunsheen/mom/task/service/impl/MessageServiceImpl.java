package com.sunsheen.mom.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.sunsheen.mom.task.dao.MessageMapper;
import com.sunsheen.mom.task.pojo.entity.MessageInfo;
import com.sunsheen.mom.task.service.MessageService;
import jakarta.annotation.Resource;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendMessage(String receiverAccount, String messageContent) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setMessageId(IdUtil.getSnowflakeNextIdStr());
        messageInfo.setReceiverAccount(receiverAccount);
        messageInfo.setMessageContent(messageContent);
        messageInfo.setIsRead(0); // 未读
        messageInfo.setCreateTime(LocalDateTime.now());
        messageMapper.insertMessage(messageInfo);
        // 实时通知用户
        messagingTemplate.convertAndSendToUser(receiverAccount, "/queue/notifications", messageContent);
    }

    @Override
    public List<MessageInfo> getUnreadMessage(String receiverAccount) {
        return messageMapper.findByReceiverAndRead(receiverAccount, 0);
    }

    @Override
    public List<MessageInfo> getAllMessage(String receiverAccount) {
        return messageMapper.findAllByReceiver(receiverAccount);
    }

    @Override
    public MessageInfo getMessageById(String messageId) {
        return messageMapper.findByMessageId(messageId);

    }

    @Override
    public void markAsRead(String messageId) {
        messageMapper.updateMessageRead(messageId, 1);
    }

    @Override
    public void markAllAsRead(String receiverAccount) {
        messageMapper.updateAllMessageRead(receiverAccount, 1);
    }
}
