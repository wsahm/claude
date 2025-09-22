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
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;

@Service(Constants.SUFFIX_DM_INFO)
@RequiredArgsConstructor
public class DataModelAnalyzeStrategyImpl implements AnalyzeStrategy {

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
		String version = version(storageStrategy, BucketEnums.DATA_MODEL_COMPONENT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.DATA_MODEL_COMPONENT_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.dataModel.name());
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
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.DATA_MODEL_COMPONENT_BUCKET.toString(), code, version, fileName);
		return resource;
	}
}
