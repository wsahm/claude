/**
 * 
 */
package com.sunsheen.mom.lcdp.generate.java.service.impl;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.lcdp.generate.java.GenerateConstants;
import com.sunsheen.mom.lcdp.generate.java.helper.GenerateHelper;
import com.sunsheen.mom.lcdp.generate.java.pojo.JavaMetadata;
import com.sunsheen.mom.lcdp.generate.java.properties.GenerateProperties;
import com.sunsheen.mom.lcdp.generate.java.service.GenerateService;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateServiceImpl
 */
@Service
public class GenerateServiceImpl implements GenerateService {
	@Autowired
	private GenerateProperties generateProperties;
	
	@Override
	public Restful generateJavaFileToProjectDirectory(JavaMetadata javaMetadata,String projectName) {
		try {
			String uuid = IdUtil.fastSimpleUUID();
			javaMetadata.setSavePath(javaMetadata.getSavePath() + uuid + "/");
			File file = GenerateHelper.genarateJavaSourceCode(javaMetadata);
			String packageName = javaMetadata.getPackageName();		
			
			HttpResponse response = HttpRequest.post(generateProperties.getOperateUrl())
					.form("file", file)
					.form("projectName",projectName)
					.form("projectType",GenerateConstants.PROJECT_TYPR)
					.form("folder",packageName)
					.form("operate","update")
					.execute();
			String path = file.getAbsolutePath();
			FileUtil.del(path.substring(0, path.indexOf(uuid) + uuid.length()));
			if (response.getStatus() == HttpStatus.HTTP_OK) {
				return new Restful(0, "生成成功", 0, "");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return new Restful(1, "生成失败", 0, "");
	}

}
