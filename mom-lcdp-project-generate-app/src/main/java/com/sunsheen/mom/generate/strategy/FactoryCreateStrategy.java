/**
 *
 */
package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;

import java.util.Map;

/**
 * 创建工厂模型文件策略
 * @author wensong
 * @date 2025年5月22日
 */
public interface FactoryCreateStrategy {
	/**
	 * 创建工厂模型文件
	 * @param projectName
	 * @param mrcSceneDto
	 * @param mrcSceneIdMap id和物质编码的映射
	 * @return
	 */
	Restful create(String projectName, MrcSceneDto mrcSceneDto, Map<Long, String> mrcSceneIdMap);
}
