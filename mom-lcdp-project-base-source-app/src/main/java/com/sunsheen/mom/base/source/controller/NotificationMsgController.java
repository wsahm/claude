package com.sunsheen.mom.base.source.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.service.NotificationMsgService;
import com.sunsheen.mom.base.source.utils.Result;

@RestController
@CrossOrigin
@RequestMapping(path = "/notification")
public class NotificationMsgController {
    @Autowired
    private UtilAndBeanFactory factory;
    @Autowired
    private NotificationMsgService notificationMsgService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private CommonParameterCfg commonParameterCfg;
    private Result result;

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:28
     * @author LQ
     * @Describe 根据是否已读获取变更提醒的消息
     * @params []
     */
    @RequestMapping("/getMsgs")
    @UserLoginToken(required = false)
    public Result getMsgsByIsRead(@RequestParam("isRead") String isRead) {
        result = factory.getResultInstance();
        try {
            result.setOk(notificationMsgService.getNotificationMsgsByIsRead(isRead));
        } catch (Exception e) {
            result.setErr(e.getMessage());
        }
        return result;
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/14 11:05
     * @author LQ
     * @Describe 编辑变更信息是否已读
     * @params [isRead, id]
     */
    @RequestMapping("/editRead")
    @UserLoginToken(required = false)
    public Result setIsRead(@RequestParam("isRead") String isRead, String id) {
        result = factory.getResultInstance();
        try {
            result.setOk(notificationMsgService.editNotificationRead(id, isRead));
        } catch (Exception e) {
            result.setErr(e.getMessage());
        }
        return result;
    }

    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/7/13 17:41
     * @author LQ
     * @Describe 根据存储桶名称清空Redis中缓存的key
     * @params [bucketName]
     */
    @RequestMapping("/clearKey")
    @UserLoginToken(required = false)
    public Result clearNotificationMsg(@RequestParam("bucketName") String bucketName) {
        result = factory.getResultInstance();
        result.setOk(redisTemplate.opsForValue().getOperations().delete(commonParameterCfg.getWebsocketBackMessage() + bucketName));
        return result;
    }
}
