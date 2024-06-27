package com.sunsheen.mom.base.source.strategy.analyze.object;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_ROLE_INFO)
@RequiredArgsConstructor
public class RoleAnalyzeStrategyImpl implements AnalyzeStrategy {

    public final StorageStrategy storageStrategy;

    @Override
    public Resource putStorage(File file) {
        String content = FileUtil.readUtf8String(file);
        String fileName = file.getName();
        RoleMetadata pageMetadata = JSON.parseObject(content, RoleMetadata.class);
        String name = pageMetadata.getMeta().getName();
        String code = pageMetadata.getMeta().getCode();
        String belong = pageMetadata.getReference().getBelong();
        String describe = pageMetadata.getMeta().getDescribe();
        String version = version(storageStrategy,BucketEnums.ROLE_BUCKET.toString(), code, file);
        Resource resource = buildResource(fileName,name, code, describe);
        resource.setBucket(BucketEnums.ROLE_BUCKET.toString());
        resource.setVersion(version);
        ResourceType resourceType = new ResourceType();
        resourceType.setCode(ObjectTypeEnums.role.name());
        resource.setResourceType(resourceType);
        resource.setBelong(belong);
        //挪移入库
        storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.ROLE_BUCKET.toString(), code, version, fileName);
        return resource;
    }
}
