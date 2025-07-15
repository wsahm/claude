package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Getter;

@Getter
public enum BucketEnums {
	TEMP_BUCKET("temp"),
	DOMAIN_BUCKET("domain"),
	SCENE_BUCKET("scene"),
	SCENE_UNIT_BUCKET("sceneUnit"),
	MRC_PROJECT_EXPECTATIONS("MrcProjectExpectations"),
	MRC_CONTROL_VIEW_UNIT("MrcControlViewUnit"),
	/**
	 * 开发的页面
	 */
	PAGE_BUCKET("page"),
	/**
	 * 开发的逻辑流
	 */
	PAGE_FLOW_BUCKET("pageFlow"),
	SERVICE_BUCKET("service"),
	ROLE_BUCKET("role"),
	DATA_BUCKET("data"),
	/**
	 * 开发页面中的组件
	 */
	PAGE_COMPONENT_BUCKET("pageComponent"),
	SERVICE_ASSEMBLE_BUCKET("serviceAssemble"),
	/**
	 * 低代码平台本身组件
	 */
	PAGE_FLOW_COMPONENT_BUCKET("pageFlowComponent"),
	BUSINESS_FLOW_COMPONENT_BUCKET("businessFlowComponent"),
	BUSINESS_COMPONENT_BUCKET("businessComponent"),
	/**
	 * 数据模型
	 */
	DATA_MODEL_COMPONENT_BUCKET("model"),
	/**
	 * 作业流
	 */
	PM_COMPONENT_BUCKET("pm"),
	ICON("icon");

	private final String value;

	private BucketEnums(String value) {
		this.value = value;
	}

	public String toString() {
		return this.value;
	}

}
