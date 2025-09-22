package com.sunsheen.mom.base.source.strategy.analyze;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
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
import java.nio.file.Paths;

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
		String icon = metadata.getMeta().getIcon();
		String version = version(storageStrategy, BucketEnums.BUSINESS_COMPONENT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.BUSINESS_COMPONENT_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();
		resourceType.setCode(ResourceTypeEnums.businessComponent.name());
		resource.setResourceType(resourceType);
		resource.setIcon(icon);
		resource.setBelong(metadata.getReference().getBelong());
        resource.setDomainCode(metadata.getSource().getDomainCode());
        Industry industry = new Industry();
        industry.setId(metadata.getSource().getDomainType());
        if (StrUtil.isBlank(industry.getId())) {
            industry = null;
        }
        resource.setIndustry(industry);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.BUSINESS_COMPONENT_BUCKET.toString(), code, version, fileName);
		//处理icon图标
		if (StrUtil.isBlank(icon)) {
			resource.setIcon(BaseSourceConstants.DEFAULT_ICON_NAME);
			return resource;
		}
		File iconFile = Paths.get(file.getParent(), icon).toFile();
		if (iconFile.exists()) {
			storageStrategy.uploadFile(FileUtil.getInputStream(iconFile), BucketEnums.ICON.toString(), iconFile.getName());
		}
		return resource;
	}
}
