package com.sunsheen.mom.generate.handler;

import java.util.Map;

import com.sunsheen.mom.generate.pojo.bo.EngineMetadataBo;
/**
 * 
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
public interface JavaCodeHandler {
	
	EngineMetadataBo dataToMetadata(Map<String, Object> data);

}
