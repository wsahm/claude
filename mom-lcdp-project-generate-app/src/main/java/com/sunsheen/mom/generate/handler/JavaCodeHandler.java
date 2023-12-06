package com.sunsheen.mom.generate.handler;

import java.util.Map;

import com.sunsheen.mom.generate.pojo.metadata.EngineMetadata;
/**
 * 
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
public interface JavaCodeHandler {
	/**
	 * 数据转换为引擎元数据
	 * 
	 * @param data
	 * @return
	 */
	EngineMetadata dataToMetadata(Map<String, Object> data);

}
