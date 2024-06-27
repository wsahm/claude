package com.sunsheen.mom.base.source.strategy.analyze;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_PFLO_INFO)
@RequiredArgsConstructor
public class PageFlowAnalyzeStrategyImpl implements AnalyzeStrategy {

    public final StorageStrategy storageStrategy;

    @Override
    public Resource putStorage(File file) {
        String content = FileUtil.readUtf8String(file);
        String fileName = file.getName();
        PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
        String name = pageFlowMetadata.getMeta().getName();
        String code = pageFlowMetadata.getMeta().getCode();
        String belong = pageFlowMetadata.getReference().getBelong();
        String describe = pageFlowMetadata.getMeta().getDescribe();
        String version = version(storageStrategy, BucketEnums.PAGE_FLOW_BUCKET.toString(), code, file);
        Resource resource = buildResource(fileName,name, code, describe);
        resource.setBucket(BucketEnums.PAGE_FLOW_BUCKET.toString());
        resource.setVersion(version);
        ResourceType resourceType = new ResourceType();
        resourceType.setCode(ResourceTypeEnums.pageFlow.name());
        resource.setResourceType(resourceType);
        resource.setBelong(belong);
        //挪移入库
        storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.PAGE_FLOW_BUCKET.toString(), code, version, fileName);
        return resource;
    }
}
