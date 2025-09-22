package com.sunsheen.mom.base.source.strategy.analyze;

import java.io.File;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.common.exception.DasException;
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
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;

@Service(Constants.SUFFIX_UNIT_INFO)
@RequiredArgsConstructor
public class SceneUnitAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		SceneUnitMetadata sceneUnitMetadata = JSON.parseObject(content, SceneUnitMetadata.class);
		String name = sceneUnitMetadata.getMeta().getName();
		String code = sceneUnitMetadata.getMeta().getCode();
		String belong = sceneUnitMetadata.getReference().getBelong();
		String describe = sceneUnitMetadata.getMeta().getDescribe();
		if (StrUtil.isBlank(describe) || describe.length() < 10) {
			throw new DasException("场景单元描述必须大于10个字");
		}
		String version = version(storageStrategy, BucketEnums.SCENE_UNIT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.SCENE_UNIT_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.sceneUnit.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
        resource.setDomainCode(sceneUnitMetadata.getReference().getMainBizDomain());
        Industry industry = new Industry();
        industry.setId(sceneUnitMetadata.getReference().getMainBizDomainType());
        if (StrUtil.isBlank(industry.getId())) {
            industry = null;
        }
        resource.setIndustry(industry);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.SCENE_UNIT_BUCKET.toString(), code, version, fileName);
		ObjectDataMetadata objectDataMetadata = sceneUnitMetadata.getReference().getObjectData();
		if (ObjectUtil.isNotEmpty(objectDataMetadata)) {
			resource.setObjectDataMetadata(objectDataMetadata);
		}
		return resource;
	}
}
