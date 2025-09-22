package com.sunsheen.mom.base.source.strategy.analyze;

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
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_SA_INFO)
@RequiredArgsConstructor
public class AssembleAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		ServiceAssembleMetadata metadata = JSON.parseObject(content, ServiceAssembleMetadata.class);
		String name = metadata.getMeta().getName();
		String code = metadata.getMeta().getCode();
		String belong = metadata.getReference().getBelong();
		String describe = metadata.getMeta().getDescribe();
		String version = version(storageStrategy, BucketEnums.ASSEMBLE_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.ASSEMBLE_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.assemble.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
        resource.setDomainCode(metadata.getReference().getMainBizDomain());
        Industry industry = new Industry();
        industry.setId(metadata.getReference().getMainBizDomainType());
        if (StrUtil.isBlank(industry.getId())) {
            industry = null;
        }
        resource.setIndustry(industry);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.ASSEMBLE_BUCKET.toString(), code, version, fileName);
		return resource;
	}
}
