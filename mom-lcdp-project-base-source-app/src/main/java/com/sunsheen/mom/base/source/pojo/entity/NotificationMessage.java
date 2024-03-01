package com.sunsheen.mom.base.source.pojo.entity;

import io.minio.messages.Event;
import lombok.Data;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;

@Data
//@Entity
//@Table(name = "mom_br_tb_msg")
public class NotificationMessage implements Serializable {
//    @Column(name = "id")
//    @Id
    private String id;
//    @Column(name = "event")
    private String event;
//    @Column(name = "happen_time")
    private String happenTime;
//    @Column(name = "bucket_name")
    private String bucketName;
//    @Column(name = "bucket_owner")
    private String bucketOwner;
//    @Column(name = "object_name")
    private String objectName;
//    @Column(name = "operate_user")
    private String operateUser;
//    @Column(name = "object_version")
    private String objectVersion;
//    @Column(name = "is_read",columnDefinition="default 'N'")
    private String isRead;

    /**
     * @return com.sunsheen.cn.mombr.entity.NotificationMessage || created at 2023/7/13 14:34
     * @author LQ
     * @Describe 根据Minio的事件转换为通知消息实体
     * @params [event]
     */
    public static NotificationMessage initialNotificationMsg(Event event) {
        NotificationMessage message = new NotificationMessage();
        String id = event.bucketName() + "-" + event.objectName() + "-" + event.eventType() + "-" + event.eventTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        message.setId(id);
        message.setBucketName(event.bucketName());
        message.setBucketOwner(event.bucketOwner());
        message.setEvent(event.eventType().name());
        message.setHappenTime(event.eventTime().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")));
        message.setObjectVersion(event.objectVersionId());
        message.setObjectName(event.objectName());
        message.setOperateUser(event.userId());
        return message;
    }
    /**
    * 
    * @author LQ
    * @Describe 普通的实体初始化
    * @params []
    * @return com.sunsheen.cn.mombr.entity.NotificationMessage || created at 2023/7/13 14:39 
    *
    */
    public static NotificationMessage getInstance() {
        return new NotificationMessage();
    }

}
