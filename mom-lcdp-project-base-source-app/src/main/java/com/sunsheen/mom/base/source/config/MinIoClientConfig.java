package com.sunsheen.mom.base.source.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.service.impl.memory.MinioMemoryServiceImpl;

import jakarta.annotation.PostConstruct;
import lombok.Data;

@Data
@Component
@ConditionalOnProperty(prefix = "mom", name = "memory", havingValue = BaseSourceConstants.MINIO)
public class MinIoClientConfig {
    @Value("${minio.url}")
    private String endpoint;
    @Value("${minio.accessKey}")
    private String accessKey;
    @Value("${minio.secretKey}")
    private String secretKey;
    @Value("${minio.bucketName}")
    private String bucketName;
    
    @Autowired
    private MinioMemoryServiceImpl minIOUtils;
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
    
    
    @PostConstruct
    public void init() {
    	try {
    		minIOUtils.createBucket(BucketLibType.DOMAIN_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.SCENE_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.SCENEUNIT_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.ROLE_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.PAGE_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.PAGECOMP_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.PAGELOGIC_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.PAGELOGICCOMP_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.BUSILOGICCOMP_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.SERVICE_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.SERVCOMP_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.BUSILOGIC_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.TEMP_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.DEVICE_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.MATERIAL_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.METHOD_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.ENVIRONMENT_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.DATA_MODEL.toString());
    		
    		minIOUtils.createBucket(BucketLibType.USER_ICON_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.COMP_TYPE_BUCKET.toString());
    		minIOUtils.createBucket(BucketLibType.NPM_CODE_BUCKET.toString());
    		
    		minIOUtils.createBucket(BucketLibType.DATA_BUCKET.toString());
    		
		} catch (Exception e) {
			e.printStackTrace();
		}
    	
    	
    }
}