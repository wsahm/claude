package com.sunsheen.mom.base.source.strategy.analyze;

import java.io.File;
import java.util.List;
import java.util.Set;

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
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;

import lombok.RequiredArgsConstructor;

@Service(Constants.SUFFIX_PFLO_INFO)
@RequiredArgsConstructor
public class PageFlowAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		PageFlowMetadata pageFlowMetadata = JSON.parseObject(content, PageFlowMetadata.class);
		String name = pageFlowMetadata.getMeta().getName();
		String code = pageFlowMetadata.getMeta().getCode();
		String belong = pageFlowMetadata.getReference().getBelong();
		String describe = pageFlowMetadata.getMeta().getDescribe();
        Set<String> refPages = pageFlowMetadata.getReference().getRefPages();
        List<PageFlowMetadata.RefFlow> pageFlows = pageFlowMetadata.getSource().getPageFlows();
        String version = version(storageStrategy, BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString());
		resource.setVersion(version);
		ResourceType resourceType = new ResourceType();

		resourceType.setCode(code.contains("BASE")?ResourceTypeEnums.pageFlowBaseComponent.name():ResourceTypeEnums.pageFlowSystemComponent.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
		resource.setDomainCode(pageFlowMetadata.getReference().getMainBizDomain());
		Industry industry = new Industry();
		industry.setId(pageFlowMetadata.getReference().getMainBizDomainType());
		if (StrUtil.isBlank(industry.getId())) {
			industry = null;
		}
		resource.setIndustry(industry);
        resource.setAttachment("refPages", JSON.toJSONString(refPages));
        resource.setAttachment("pageFlows", JSON.toJSONString(pageFlows));
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), code, version, fileName);
		return resource;
	}
}
