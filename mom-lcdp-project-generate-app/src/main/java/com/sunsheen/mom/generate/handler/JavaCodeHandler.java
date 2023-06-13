package com.sunsheen.mom.generate.handler;

import java.util.Map;

import com.sunsheen.mom.generate.pojo.JavaMetadata;
/**
 * 
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
public interface JavaCodeHandler {
	
	JavaMetadata dataToModel(Map<String, Object> data);

}
