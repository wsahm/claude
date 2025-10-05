package com.sunsheen.mom.base.source.strategy.analyze;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_RECON_TEMPLATE_INFO)
@RequiredArgsConstructor
public class ReconTemplateAnalyzeStrategyImpl implements AnalyzeStrategy {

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
		String version = version(storageStrategy, BucketEnums.RECON_TEMPLATE_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.RECON_TEMPLATE_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.reconstitutionTemplate.name());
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
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.RECON_TEMPLATE_BUCKET.toString(), code, version, fileName);
		ObjectDataMetadata objectDataMetadata = sceneUnitMetadata.getReference().getObjectData();
		if (ObjectUtil.isNotEmpty(objectDataMetadata)) {
			resource.setObjectDataMetadata(objectDataMetadata);
		}
		return resource;
	}
}
