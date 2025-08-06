package com.sunsheen.mom.base.source.strategy.analyze;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * ClassName: SpecializedAnalyzeStrategyImpl
 * Package: com.sunsheen.mom.base.source.strategy.analyze
 * Description:
 *
 */
@Service(Constants.MRCSPECIALIZED_INFO)
@RequiredArgsConstructor
public class SpecializedAnalyzeStrategyImpl implements AnalyzeStrategy {

    public final StorageStrategy storageStrategy;

    @Override
    public Resource putStorage(File file) {
        String content = FileUtil.readUtf8String(file);
        String fileName = file.getName();
        DataModelMetadata metadata = JSON.parseObject(content, DataModelMetadata.class);
        String name = metadata.getMeta().getName();
        String code = metadata.getMeta().getCode();
        String belong = metadata.getReference().getBelong();
        String describe = metadata.getMeta().getDescribe();
        String version = version(storageStrategy, BucketEnums.MRC_SPECIALIZED_BUCKET.toString(), code, file);
        Resource resource = buildResourceMrc(fileName, name, code, describe,content);
        resource.setBucket(BucketEnums.MRC_SPECIALIZED_BUCKET.toString());
        resource.setVersion(version);
        ResourceType resourceType = new ResourceType();
        resourceType.setCode(ResourceTypeEnums.mrcSpecialized.name());
        resource.setResourceType(resourceType);
        resource.setBelong(belong);
        //挪移入库
        storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.MRC_SPECIALIZED_BUCKET.toString(), code, version, fileName);
        return resource;
    }
}
