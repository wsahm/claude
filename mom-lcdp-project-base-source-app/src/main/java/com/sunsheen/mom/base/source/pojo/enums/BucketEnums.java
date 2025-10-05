package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Getter;

@Getter
public enum BucketEnums {
	TEMP_BUCKET("temp"),
	DOMAIN_BUCKET("domain"),
	SCENE_BUCKET("scene"),
	SCENE_UNIT_BUCKET("sceneUnit"),
    /**
     * 重构候选模板
     */
    RECON_TEMPLATE_BUCKET("reconstitutionTemplate"),
	/**
	 * 期望
	 */
	MRC_PROJECT_EXPECTATIONS("MrcProjectExpectations"),
	/**
	 * 视图单元
	 */
	MRC_CONTROL_VIEW_UNIT("MrcControlViewUnit"),
	/**
	 * 视图
	 */
	MRC_CONTROL_VIEW("MrcControlView"),
	/**
	 * 数据采集-角色
	 */
	MRC_ROLE("mrcRole"),
	/**
	 * 专业
	 */
	/**
	 * 	数据采集-业务对象
	 */
	MRC_BUSINESS_GATHER("mrcBusinessGather"),
	/**
	 * 数据采集-业务文档
	 */
	MRC_DOC_GATHER("mrcDocGather"),
	/**
	 * 数据采集-管控指标
	 */
	MRC_CONTROL_INDEX("mrcControlIndex"),
	MRC_SPECIALIZED_BUCKET("mrcSpecialized"),
	/**
	 * 工厂
	 */
	MRC_FACTORY_BUCKET("mrcFactory"),
	/**
	 * 业务域
	 */
	MRC_FACTORY_REGION_BUCKET("mrcFactoryRegion"),
	/**
	 * 业务场景
	 */
	MRC_FACTORY_SCENE_BUCKET("mrcFactoryScene"),
	/**
	 * 场景连线图
	 */
	MRC_FACTORY_SCENE_LINE("mrcFactorySceneLine"),
	/**
	 * 场景状态图
	 */
	MRC_FACTORY_SCENE_NODE("mrcFactorySceneNode"),
	/**
	 * 场景单元
	 */
	MRC_SCENE_UNITS("mrcSceneUnits"),
	/**
	 * 开发的页面
	 */
	PAGE_BUCKET("page"),
	/**
	 * 对象服务
	 */
	SERVICE_BUCKET("service"),
	ROLE_BUCKET("role"),
	DATA_BUCKET("data"),
	/**
	 * 开发页面中的组件
	 */
	PAGE_COMPONENT_BUCKET("pageComponent"),
	SERVICE_ASSEMBLE_BUCKET("serviceAssemble"),
	/**
	 * 服务
	 */
	ASSEMBLE_BUCKET("assemble"),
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
