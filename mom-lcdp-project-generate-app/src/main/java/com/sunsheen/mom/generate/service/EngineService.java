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
	Restful generateJavaFileToProjectDirectory(JavaMetadata javaMetadata,String projectName);
}
