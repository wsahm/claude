package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Paths;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.BusinessComponentRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;

import cn.hutool.core.util.ZipUtil;
import jakarta.annotation.Resource;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service("download" + BaseSourceConstants.BUSINESS_COMPONENT_BUCKET)
public class BusinessComponentDownloadStrategy implements DownloadStrategy {


	@Resource
	public StorageStrategy storageStrategy;

	@Resource
	public ResourceRepository resourceRepository;

	@Override
	public DownloadVo download(String id) {
		com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceRepository.findById(id).get();
		File file = storageStrategy.getFile(ResourceTypeEnums.businessComponent.name(), resource.getFileName());
		DownloadVo downloadVo = new DownloadVo();
		downloadVo.setFileName(file.getName());
		downloadVo.setFile(file);
		return downloadVo;
	}

}
