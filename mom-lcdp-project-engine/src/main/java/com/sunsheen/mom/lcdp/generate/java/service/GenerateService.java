/**
 * 
 */
package com.sunsheen.mom.lcdp.generate.java.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.lcdp.generate.java.pojo.JavaMetadata;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateService
 */
public interface GenerateService {
	Restful generateJavaFileToProjectDirectory(JavaMetadata javaMetadata,String projectName);
}
