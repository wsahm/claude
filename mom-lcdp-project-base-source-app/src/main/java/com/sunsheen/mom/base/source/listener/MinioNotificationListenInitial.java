package com.sunsheen.mom.base.source.listener;

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.factory.UtilAndBeanFactory;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class MinioNotificationListenInitial {

    @Resource
    private MinIoClientConfig clientConfig;
    @Resource
    private RedisTemplate<String, LinkedBlockingQueue<String>> redisTemplate;
    @Resource
    private CommonParameterCfg commonParameterCfg;
    @Resource
    private UtilAndBeanFactory factory;

    Logger logger = LoggerFactory.getLogger(MinioNotificationListenInitial.class);

//    @PostConstruct
    public void init() throws Exception {
        MinIOUtils minIOUtils = factory.gtMinIOUtilsInstance(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
        System.out.println(minIOUtils.getAllBuckets().size());
    }
}
