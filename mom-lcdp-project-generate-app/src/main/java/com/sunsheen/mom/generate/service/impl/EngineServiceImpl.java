/**
 * 
 */
package com.sunsheen.mom.generate.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.GenerateConstants;
import com.sunsheen.mom.generate.helper.GenerateHelper;
import com.sunsheen.mom.generate.pojo.JavaMetadata;
import com.sunsheen.mom.generate.pojo.dto.ProjectDto;
import com.sunsheen.mom.generate.service.EngineService;
import com.sunsheen.mom.generate.service.ProjectService;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateServiceImpl
 */
@Service
public class EngineServiceImpl implements EngineService {
	@Autowired
	private ProjectService projectService;
	
	@Override
	public Restful generateJavaFileToProjectDirectory(JavaMetadata javaMetadata,String projectName) {
		try {
			String uuid = IdUtil.fastSimpleUUID();
			javaMetadata.setSavePath(javaMetadata.getSavePath() + uuid + File.separator);
			File file = GenerateHelper.genarateJavaSourceCode(javaMetadata);
			String packageName = javaMetadata.getPackageName();		
			
			ProjectDto projectDto = new ProjectDto(convertFileToMultipartFile(file), GenerateConstants.PROJECT_TYPR, projectName, packageName, "update");
			
			Restful restful = projectService.operate(projectDto);
			/*
			HttpResponse response = HttpRequest.post(generateProperties.getOperateUrl())
					.form("file", file)
					.form("projectName",projectName)
					.form("projectType",GenerateConstants.PROJECT_TYPR)
					.form("folder",packageName)
					.form("operate","update")
					.execute();
					*/
			String path = file.getAbsolutePath();
			FileUtil.del(path.substring(0, path.indexOf(uuid) + uuid.length()));
			if (restful.getCode() == Restful.CODE_OK) {
				return new Restful(0, "生成成功", 0, "");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return new Restful(1, "生成失败", 0, "");
	}

	/**
	 * File转换为MultipartFile
	 * @param file
	 * @return
	 * @throws IOException
	 */
	private static MultipartFile convertFileToMultipartFile(File file) throws IOException {
        // 创建一个FileItem对象
        FileItem fileItem = new DiskFileItem("file", Files.probeContentType(file.toPath()), false, file.getName(), (int) file.length(), file.getParentFile());

        // 读取文件内容并写入FileItem
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            //IOUtils.copy(fileInputStream, fileItem.getOutputStream());
            IoUtil.copy(fileInputStream, fileItem.getOutputStream());
        }

        // 创建一个CommonsMultipartFile对象
        MultipartFile multipartFile = new CommonsMultipartFile(fileItem);

        return multipartFile;
    }
}
