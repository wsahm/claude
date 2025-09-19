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
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;

@Service(Constants.SUFFIX_PAGE_INFO)
@RequiredArgsConstructor
public class PageAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		PageMetadata pageMetadata = JSON.parseObject(content, PageMetadata.class);
		String name = pageMetadata.getMeta().getName();
		String code = pageMetadata.getMeta().getCode();
		String belong = pageMetadata.getReference().getBelong();
		String describe = pageMetadata.getMeta().getDescribe();
		String version = version(storageStrategy, BucketEnums.PAGE_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.PAGE_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.page.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
        resource.setDomainCode(pageMetadata.getReference().getMainBizDomain());
        Industry industry = new Industry();
        industry.setId(pageMetadata.getReference().getMainBizDomainType());
        if (StrUtil.isBlank(industry.getId())) {
            industry = null;
        }
        resource.setIndustry(industry);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.PAGE_BUCKET.toString(), code, version, fileName);
		ObjectDataMetadata objectDataMetadata = pageMetadata.getReference().getObjectData();
		if (ObjectUtil.isNotEmpty(objectDataMetadata)) {
			resource.setObjectDataMetadata(objectDataMetadata);
		}
		return resource;
	}
}
