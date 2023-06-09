package com.sunsheen.mom.lcdp.generate.java.handler;

import java.util.Map;

import com.sunsheen.mom.lcdp.generate.java.pojo.JavaMetadata;
/**
 * 
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
public interface JavaCodeHandler {
	
	JavaMetadata dataToModel(Map<String, Object> data);

}
