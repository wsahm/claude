package com.sunsheen.mom.base.source.strategy.analyze;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BusinessComponentMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_BS_INFO)
@RequiredArgsConstructor
public class BusinessAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		BusinessComponentMetadata metadata = JSON.parseObject(content, BusinessComponentMetadata.class);
		String name = metadata.getMeta().getName();
		String code = metadata.getMeta().getCode();
		String describe = metadata.getMeta().getDescribe();
		String version = version(storageStrategy, BucketEnums.BUSINESS_COMPONENT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.BUSINESS_COMPONENT_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.serviceAssemble.name());
		resource.setResourceType(resourceType);
		resource.setBelong(metadata.getReference().getBelong());
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.BUSINESS_COMPONENT_BUCKET.toString(), code, version, fileName);
		return resource;
	}
}
