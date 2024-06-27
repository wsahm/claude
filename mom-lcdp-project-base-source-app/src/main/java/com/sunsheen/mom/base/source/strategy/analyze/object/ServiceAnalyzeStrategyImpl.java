package com.sunsheen.mom.base.source.strategy.analyze.object;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_SERVICE_INFO)
@RequiredArgsConstructor
public class ServiceAnalyzeStrategyImpl implements AnalyzeStrategy {

    public final StorageStrategy storageStrategy;

    @Override
    public Resource putStorage(File file) {
        String content = FileUtil.readUtf8String(file);
        String fileName = file.getName();
        ServiceMetadata pageMetadata = JSON.parseObject(content, ServiceMetadata.class);
        String name = pageMetadata.getMeta().getName();
        String code = pageMetadata.getMeta().getCode();
        String belong = pageMetadata.getReference().getBelong();
        String describe = pageMetadata.getMeta().getDescribe();
        String version = version(storageStrategy, BucketEnums.SERVICE_BUCKET.toString(), code, file);
        Resource resource = buildResource(fileName,name, code, describe);
        resource.setBucket(BucketEnums.SERVICE_BUCKET.toString());
        resource.setVersion(version);
        ResourceType resourceType = new ResourceType();
        resourceType.setCode(ObjectTypeEnums.service.name());
        resource.setResourceType(resourceType);
        resource.setBelong(belong);
        //挪移入库
        storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.SERVICE_BUCKET.toString(), code, version, fileName);
        return resource;
    }
}
