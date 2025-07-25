package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Paths;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;

import cn.hutool.core.util.ZipUtil;
import lombok.RequiredArgsConstructor;

//@Service("download" + BaseSourceConstants.BUSINESS_FLOW_COMPONENT_BUCKET)
/*@RequiredArgsConstructor
public class BusinessFlowDownloadStrategy implements DownloadStrategy {

	@Autowired
	private BaseSourceProperties baseSourceProperties;

	@Autowired
	public StorageStrategy storageStrategy;

	@Autowired
	public ResourceRepository resourceRepository;

	@Override
	public DownloadVo download(String id) {
		Resource businessComponent = resourceRepository.findById(id).get();

		//创建临时目录
		File tmpFile = createTemp(baseSourceProperties.getTmpPath(), businessComponent.getCode());
		File file1 = storageStrategy.getFile(ResourceTypeEnums.businessFlowComponent.name(), businessComponent.getOrigin(), businessComponent.getFileName());
		File filePath = Paths.get(tmpFile.getPath(), file1.getName()).toFile();

		copyFile(file1, filePath, businessComponent);

		String zipFile = Paths.get(baseSourceProperties.getTmpPath(), businessComponent.getCode() + ".zip").toString();
		File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
		DownloadVo downloadVo = new DownloadVo();
		downloadVo.setFileName(file.getName());
		downloadVo.setFile(file);
		FileClearTask.path.push(baseSourceProperties.getTmpPath());
		return downloadVo;
	}

}*/
