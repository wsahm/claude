package com.sunsheen.mom.base.source.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import jakarta.annotation.Resource;

@Component
public class MinioNotificationListenInitial {

    @Resource
    private MinIoClientConfig clientConfig;

    Logger logger = LoggerFactory.getLogger(MinioNotificationListenInitial.class);

    //    @PostConstruct
    public void init() throws Exception {
        MinIOUtils minIOUtils = MinIOUtils.getMinIoUtils(clientConfig.getEndpoint(), clientConfig.getAccessKey(), clientConfig.getSecretKey());
        System.out.println(minIOUtils.getAllBuckets().size());
    }
}
