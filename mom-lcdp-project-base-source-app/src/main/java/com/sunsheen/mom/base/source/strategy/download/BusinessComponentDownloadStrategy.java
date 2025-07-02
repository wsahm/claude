package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Paths;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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
				// 读文件内容
				String content = FileUtil.readString(file1 + File.separator + str);
				JSONObject jsonObject = JSON.parseObject(content);
				// 修改版本
				jsonObject.getJSONObject("meta").put("version", businessComponent.getVersion());
				FileUtil.writeString(jsonObject, filePath);
			}
		} else {
			File filePath = Paths.get(tmpFile.getPath(), file1.getName()).toFile();
			// 读文件内容
			String content = FileUtil.readString(file1);
			JSONObject jsonObject = JSON.parseObject(content);
			// 修改版本
			jsonObject.getJSONObject("meta").put("version", businessComponent.getVersion());
			FileUtil.writeString(jsonObject, filePath);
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
