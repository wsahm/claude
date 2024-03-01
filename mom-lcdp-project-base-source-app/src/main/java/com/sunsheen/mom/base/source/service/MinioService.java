package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.utils.MinIOUtils;
import io.minio.MinioClient;
import org.springframework.stereotype.Service;

@Service
public class MinioService {
    /**
    * 
    * @author LQ
    * @Describe 创建并返回Minio客户端
    * @params [endPoint, accessKey, secretKey, bucketName] minio的url、账号、密码及操作的存储桶
    * @return io.minio.MinioClient || created at 2023/7/5 16:54 
    *
    */
    public MinioClient getMinioClient(String endPoint, String accessKey, String secretKey, String bucketName){
        return new MinIOUtils(endPoint,accessKey,secretKey).createMinioClient();
    }
}
