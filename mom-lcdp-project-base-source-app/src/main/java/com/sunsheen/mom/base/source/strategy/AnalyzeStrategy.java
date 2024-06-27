package com.sunsheen.mom.base.source.strategy;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;

import java.io.File;

/**
 * 入库解析
 */
public interface AnalyzeStrategy {
    Resource putStorage(File file);

    default Resource buildResource(String fileName, String name, String code, String describe) {
        Resource resource = new Resource();
        resource.setId(StrUtil.getPrimaryKey());
        resource.setCode(code);
        resource.setName(name);
        resource.setFileName(fileName);
        resource.setDescription(describe);
        long now = System.currentTimeMillis();
        resource.setCreateTime(now);
        resource.setUpdateTime(now);
        return resource;
    }

    /**
     * 计算版本
     *
     * @return
     */
    default String version(StorageStrategy storageStrategy, String bucketName, String code, File file) {
        String fileName = file.getName();
        float version = 1.0F;
        boolean flag = false;
        do {
            boolean isExist = storageStrategy.isObjectExist(bucketName, code, String.valueOf(version), fileName);
            if (isExist) {
                File existFile = storageStrategy.getFile(bucketName, code, String.valueOf(version), fileName);
                //如果文件不相同,就使用版本升级
                if (!FileUtil.contentEquals(existFile, file)) {
                    flag = true;
                }
            }
            if (flag) {
                version = version + 0.1F;
            }
        } while (flag);
        return String.valueOf(version);
    }
}
