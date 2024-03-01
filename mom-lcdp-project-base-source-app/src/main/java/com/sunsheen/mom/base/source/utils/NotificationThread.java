package com.sunsheen.mom.base.source.utils;

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.pojo.entity.Email;
import com.sunsheen.mom.base.source.pojo.entity.NotificationMessage;
import com.sunsheen.mom.base.source.service.WebSocketServer;
import io.minio.CloseableIterator;
import io.minio.Result;
import io.minio.messages.Event;
import io.minio.messages.NotificationRecords;
import jakarta.websocket.Session;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class NotificationThread extends Thread {
    //当文件变更时，如用户不在线则消息临时存储到Redis后台中，当用户上线时再推送
    private RedisTemplate<String, LinkedBlockingQueue<NotificationMessage>> redisTemplate;
    //公共的配置文件参数
    private CommonParameterCfg commonParameterCfg;
    //封装有工具类和实体的初始化方法
    private UtilAndBeanFactory factory;
    //
//    private FileUserRepository fileUserRepository;
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private Logger logger = LoggerFactory.getLogger(NotificationThread.class);

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public void setRedisTemplate(RedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void setCommonParameterCfg(CommonParameterCfg commonParameterCfg) {
        this.commonParameterCfg = commonParameterCfg;
    }

    public void setUtilAndBeanFactory(UtilAndBeanFactory factory) {
        this.factory = factory;
    }
//    public void setFileUserRepository(FileUserRepository fileUserRepository){
//        this.fileUserRepository=fileUserRepository;
//    }

    @SneakyThrows
    public void run() {
        //每个存储桶添加监听事件
        MinIOUtils minIOUtils = factory.gtMinIOUtilsInstance(endpoint, accessKey, secretKey);
        logger.debug("当前线程为：thread" + currentThread().getId() + ",名称为：" + currentThread().getName() + "，存储桶名称：" + this.bucketName + " MinioUtils是否为空" + (minIOUtils == null));
        CloseableIterator<Result<NotificationRecords>> results = minIOUtils.listenBucketNotification(this.bucketName);
        logger.debug(String.format("存储桶{%s}的消息接收中...", this.bucketName));
        //组装未登录时获取的后台消息

        for (CloseableIterator<Result<NotificationRecords>> it = results; it.hasNext(); ) {
            Result<NotificationRecords> r = it.next();
            NotificationRecords records = r.get();
            for (Event event : records.events()) {
                Session wssession = WebSocketServer.currSessionMap.get(commonParameterCfg.getWebsocketPrefix() + bucketName);
                if (wssession != null) {
                    WebSocketServer.sendMessage(wssession, "Event " + event.eventType() + " occurred at " + event.eventTime() + " for " + event.bucketName() + " user:" + event.userId() + "operated /" + event.objectName());
                } else {
                    logger.error("用户未登录、连接，请做后台处理");
                    //给本系统库内部的人员存储通知信息，离线保存提醒信息，上线则通知
                    boolean isSave = saveToBackNotificationMsgs(event);
//                    List<String> usersEmail=fileUserRepository.getUsersEmailByFile(event.objectName());
                    //给获取过本文件的用户发送邮件通知
//                    sendNotificationMsgForMail(event,minIOUtils,usersEmail);
                }
            }
        }

    }

    /**
     * @return boolean || created at 2023/7/14 11:14
     * @author LQ
     * @Describe 保存后台提醒信息到Redis中
     * @params [event]
     */
    private boolean saveToBackNotificationMsgs(Event event) {
        try {
            //获取redis中现有对应key的值
            LinkedBlockingQueue<NotificationMessage> messageList = redisTemplate.opsForValue().get(commonParameterCfg.getWebsocketBackMessage() + bucketName);
            //如果key不存在则新建一个
            messageList = messageList != null ? messageList : new LinkedBlockingQueue<>();
            messageList.add(NotificationMessage.initialNotificationMsg(event));
            //再写入到对应的key中
            redisTemplate.opsForValue().set(commonParameterCfg.getWebsocketBackMessage() + bucketName, messageList);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    /**
     * @return boolean || created at 2023/7/14 16:16
     * @author LQ
     * @Describe 发送文件变更提醒的消息给拉取过他的人
     * @params [event, minIOUtils]
     */
    private boolean sendNotificationMsgForMail(Event event, MinIOUtils minIOUtils, List<String> userEmails) {
        try {
            //邮件主体信息
            Email email = factory.getEmailInstance();
            email.setTos(userEmails.toArray(new String[0]));
            email.setSubject(String.format("【%S】内容变更提醒", event.objectName()));
            email.setContent("Event " + event.eventType() + " occurred at " + event.eventTime() + " for " + event.bucketName() + " user:" + event.userId() + "operated /" + event.objectName());
            //附件信息
            InputStream fis = minIOUtils.getObject(event.bucketName(), event.objectName());
            String[] fold = event.objectName().split("/");
            String fileName = fold.length > 0 ? fold[fold.length - 1] : event.objectName();
            File file = File.createTempFile(fileName, fileName.substring(fileName.lastIndexOf(".")));
            inputStreamToFile(fis, file);
            //发送邮件
            factory.gtMailUtilsInstance().enclosureEmail(email, file);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    /**
     * InputStream转 File类型
     *
     * @param ins
     * @param file
     */
    public static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            ins.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
