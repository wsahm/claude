/**
 * 
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.bo.EngineMetadataBo;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateService
 */
public interface EngineService {
	/**
	 * 生成java文件并存放到工程目录
	 * @param engineMetadataBo 包括java元数据信息与依赖信息
	 * @return
	 */
	Restful generateJavaFileToProjectDirectory(EngineMetadataBo engineMetadataBo);
	
	
}
