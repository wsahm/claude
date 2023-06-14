/**
 * 
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.JavaMetadata;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateService
 */
public interface EngineService {
	/**
	 * 生成java文件并存放到工程目录
	 * @param javaMetadata 元数据信息
	 * @return
	 */
	Restful generateJavaFileToProjectDirectory(JavaMetadata javaMetadata);
	
	
}
