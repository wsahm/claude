package com.sunsheen.mom.base.source.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class MinIoClientConfig {
    @Value("${minio.url}")
    private String endpoint;
    @Value("${minio.accessKey}")
    private String accessKey;
    @Value("${minio.secretKey}")
    private String secretKey;
    @Value("${minio.bucketName}")
    private String bucketName;
//    @Value("${minio.deviceBucket}")
//    private String deviceBucket;
//    @Value("${minio.roleBucket}")
//    private String roleBucket;
//    @Value("${minio.methodbucket}")
//    private String methodbucket;
//    @Value("${minio.meterialBucket}")
//    private String meterialBucket;
//    @Value("${minio.environmentBucket}")
//    private String environmentBucket;
}