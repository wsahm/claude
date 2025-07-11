package com.sunsheen.mom.base.source.strategy.download;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service("download" + BaseSourceConstants.SERVICE_FONT_BUCKET)
public class ServiceComponentDownloadStrategy implements DownloadStrategy {


	@Resource
	public StorageStrategy storageStrategy;

	@Resource
	public ResourceRepository resourceRepository;

	@Override
	public DownloadVo download(String id) {
		com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceRepository.findById(id).get();
		File file = storageStrategy.getFile(ResourceTypeEnums.serviceAssemble.name(), resource.getFileName());
		DownloadVo downloadVo = new DownloadVo();
		downloadVo.setFileName(file.getName());
		downloadVo.setFile(file);
		return downloadVo;
	}

}
