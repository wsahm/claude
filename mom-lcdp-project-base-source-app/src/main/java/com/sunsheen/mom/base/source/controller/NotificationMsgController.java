package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.annotation.PassToken;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.service.NotificationMsgService;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@CrossOrigin
@RequestMapping(path = "/notification")
public class NotificationMsgController {
    @Resource
    private UtilAndBeanFactory factory;
    @Resource
    private NotificationMsgService notificationMsgService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private CommonParameterCfg commonParameterCfg;
    private Result result;

    /**
    *
    * @author LQ
    * @Describe 根据是否已读获取变更提醒的消息
    * @params []
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:28
    *
    */
    @RequestMapping("/getMsgs")
    @PassToken
    public Result getMsgsByIsRead(@RequestParam("isRead") String isRead){
        result=factory.getResultInstance();
        try {
            result.setOk(notificationMsgService.getNotificationMsgsByIsRead(isRead));
        }catch (Exception e){
            result.setErr(e.getMessage());
        }
        return result;
    }
    /**
    * 
    * @author LQ
    * @Describe 编辑变更信息是否已读
    * @params [isRead, id]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/14 11:05
    *
    */
    @RequestMapping("/editRead")
    @PassToken
    public Result setIsRead(@RequestParam("isRead") String isRead,String id){
        result=factory.getResultInstance();
        try {
            result.setOk(notificationMsgService.editNotificationRead(id,isRead));
        }catch (Exception e){
            result.setErr(e.getMessage());
        }
        return result;
    }
    /**
    *
    * @author LQ
    * @Describe 根据存储桶名称清空Redis中缓存的key
    * @params [bucketName]
    * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:41
    *
    */
    @RequestMapping("/clearKey")
    @PassToken
    public Result clearNotificationMsg(@RequestParam("bucketName") String bucketName){
        result=factory.getResultInstance();
        result.setOk(redisTemplate.opsForValue().getOperations().delete(commonParameterCfg.getWebsocketBackMessage()+bucketName));
        return result;
    }
}
