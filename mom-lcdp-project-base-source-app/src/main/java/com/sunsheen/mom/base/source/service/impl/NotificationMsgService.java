package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.entity.NotificationMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationMsgService {
    /**
    * 
    * @author LQ
    * @Describe 根据是否已读获取变更提醒的消息
    * @params [isRead]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.NotificationMessage> || created at 2023/7/13 17:22
    *
    */
    public List<NotificationMessage> getNotificationMsgsByIsRead(String isRead){
        return new ArrayList<>();
    }
    /**
    * 
    * @author LQ
    * @Describe 编辑变更提醒的消息是否已读
    * @params [id, isRead]
    * @return boolean || created at 2023/7/14 10:48 
    *
    */
    public boolean editNotificationRead(String id,String isRead){
        return true;
    }
 }
