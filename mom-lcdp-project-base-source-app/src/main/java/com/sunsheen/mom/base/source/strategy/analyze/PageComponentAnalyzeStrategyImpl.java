package com.sunsheen.mom.base.source.strategy.analyze;

import java.io.File;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.strategy.AnalyzeStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;

import lombok.RequiredArgsConstructor;

@Service(Constants.SUFFIX_PCOM_INFO)
@RequiredArgsConstructor
public class PageComponentAnalyzeStrategyImpl implements AnalyzeStrategy {

	public final StorageStrategy storageStrategy;

	@Override
	public Resource putStorage(File file) {
		String content = FileUtil.readUtf8String(file);
		String fileName = file.getName();
		PageCombineComponentMetadata pageCombineComponentMetadata = JSON.parseObject(content, PageCombineComponentMetadata.class);
		String name = pageCombineComponentMetadata.getMeta().getName();
		String code = pageCombineComponentMetadata.getMeta().getCode();
		String belong = pageCombineComponentMetadata.getReference().getBelong();
		String describe = pageCombineComponentMetadata.getMeta().getDescribe();
		String icon = pageCombineComponentMetadata.getMeta().getIcon();
		String version = version(storageStrategy, BucketEnums.PAGE_COMPONENT_BUCKET.toString(), code, file);
		Resource resource = buildResource(fileName, name, code, describe);
		resource.setBucket(BucketEnums.PAGE_COMPONENT_BUCKET.toString());
		resource.setVersion(version);
		resource.setIcon(icon);
		ResourceType resourceType = new ResourceType();
		// 处理页面构件子类型
		resourceType.setCode(resource.getCode().contains("COCP")?ResourceTypeEnums.pageCombineComponent.name():ResourceTypeEnums.pageBaseComponent.name());
		resource.setResourceType(resourceType);
		resource.setBelong(belong);
		//挪移入库
		storageStrategy.uploadFile(FileUtil.getInputStream(file), BucketEnums.PAGE_COMPONENT_BUCKET.toString(), code, version, fileName);
		//处理icon图标
		if (StrUtil.isBlank(icon)) {
			resource.setIcon(BaseSourceConstants.DEFAULT_ICON_NAME);
			return resource;
		}
		File iconFile = Paths.get(file.getParent(), icon).toFile();
		storageStrategy.uploadFile(FileUtil.getInputStream(iconFile), BucketEnums.ICON.toString(), iconFile.getName());
		return resource;

	}
}
