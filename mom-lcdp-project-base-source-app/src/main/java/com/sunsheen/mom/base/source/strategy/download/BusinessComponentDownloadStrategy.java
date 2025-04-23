package com.sunsheen.mom.base.source.strategy.download;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.BusinessComponentRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;

import java.io.File;
import java.nio.file.Paths;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service("download" + BaseSourceConstants.BUSINESS_COMPONENT_BUCKET)
public class BusinessComponentDownloadStrategy implements DownloadStrategy {

	@Resource
	private BaseSourceProperties baseSourceProperties;

	@Resource
	public StorageStrategy storageStrategy;

	@Resource
	public BusinessComponentRepository businessComponentRepository;

	@Override
	public DownloadVo download(String id) {
		BusinessComponent businessComponent = businessComponentRepository.findById(id).get();

		//创建临时目录
		File tmpFile = createTemp(baseSourceProperties.getTmpPath(), businessComponent.getCode());
		File file1 = storageStrategy.getFile(ResourceTypeEnums.businessComponent.name(), businessComponent.getCode());
		String[] list = file1.list();
		if (list != null) {
			for (String str : list) {
				File filePath = Paths.get(tmpFile.getPath(), str).toFile();
				FileUtil.writeFromStream(FileUtil.getInputStream(file1 + File.separator + str), filePath);
			}
		} else {
			File filePath = Paths.get(tmpFile.getPath(), file1.getName()).toFile();
			FileUtil.writeFromStream(FileUtil.getInputStream(file1), filePath);
		}

		String zipFile = Paths.get(baseSourceProperties.getTmpPath(), businessComponent.getCode() + ".zip").toString();
		File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
		DownloadVo downloadVo = new DownloadVo();
		downloadVo.setFileName(file.getName());
		downloadVo.setFile(file);
		FileClearTask.path.push(baseSourceProperties.getTmpPath());
		return downloadVo;
	}

}
