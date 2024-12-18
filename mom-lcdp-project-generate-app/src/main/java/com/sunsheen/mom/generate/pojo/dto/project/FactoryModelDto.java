package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

import java.util.List;

/**
 * 工厂模型实体类
 * @author wanfulin
 * @date 2024.11.28
 */
@Data
public class FactoryModelDto {

	// 画布节点数据
	private String graphData;

	// 所属工作单元
	private String unit;

	// 所属工作中心
	private String center;

	// 所属区域
	private String area;

	// 所属工厂
	private String factory;

	// 所属企业
	private String enterprise;

	// 所属工程
	private List<String> project;

	// 键
	private String key;

	public void handleKey() {
		key = enterprise;
		if (!unit.isBlank()) {
			key += '_' + unit;
		} if (!center.isBlank()) {
			key += '_' + center;
		} if (!area.isBlank()) {
			key += '_' + area;
		} if (!factory.isBlank()) {
			key += '_' + factory;
		}
	}
}
