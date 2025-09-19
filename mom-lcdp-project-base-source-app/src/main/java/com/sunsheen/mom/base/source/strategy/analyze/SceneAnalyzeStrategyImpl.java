package com.sunsheen.mom.base.source.strategy.analyze;

import java.io.File;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;

@Service(Constants.SUFFIX_SCEN_INFO)
@RequiredArgsConstructor
public class SceneAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);
		String name = sceneMetadata.getMeta().getName();
		String code = sceneMetadata.getMeta().getCode();
		String belong = sceneMetadata.getReference().getBelong();
		String describe = sceneMetadata.getMeta().getDescribe();
		String version = version(storageStrategy, BucketEnums.SCENE_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.SCENE_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.scene.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
        resource.setDomainCode(sceneMetadata.getReference().getMainBizDomain());
        Industry industry = new Industry();
        industry.setId(sceneMetadata.getReference().getMainBizDomainType());
        if (StrUtil.isBlank(industry.getId())) {
            industry = null;
        }
        resource.setIndustry(industry);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.SCENE_BUCKET.toString(), code, version, fileName);
		ObjectDataMetadata objectDataMetadata = sceneMetadata.getReference().getObjectData();
		if (ObjectUtil.isNotEmpty(objectDataMetadata)) {
			resource.setObjectDataMetadata(objectDataMetadata);
		}
		return resource;
	}
}
