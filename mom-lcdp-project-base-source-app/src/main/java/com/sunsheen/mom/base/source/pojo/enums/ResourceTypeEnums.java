package com.sunsheen.mom.base.source.pojo.enums;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

@Getter
public enum ResourceTypeEnums {

	domain("域"),

	subDomain("子域"),

	scene("场景"),

	sceneUnit("场景单元"),
    object("对象"),
    assemble("服务"),
    page("页面"),
    dataModel("数据模型"),
    reconstitutionTemplate("重构候选模板"),
    pageComponent("页面构件"),
    pageFlowComponent("页面逻辑流构件"),
    serviceAssemble("服务装配构件"),
    businessComponent("业务构件"),

	mrcProjectExpectations("期望"),

	mrcBusinessGather("业务对象"),

	mrcDocGather("业务文档"),

	mrcControlIndex("管控指标"),

	mrcRole("角色"),

	mrcControlView("管控视图"),

	mrcSpecialized("专业"),

	mrcControlViewUnit("视图单元"),

	mrcFactory("工厂"),

	mrcFactoryRegion("业务域"),

	mrcFactoryScene("业务场景"),

	mrcFactorySceneLine("场景连线图"),

	mrcFactorySceneNode("场景状态图"),

	mrcSceneUnits("场景单元"),

	componentType("构件分类"),

	/**
	 * 构件插入后缀
	 */
	pageFlowSystemComponentSuffix("页面逻辑构件"),
	serviceAssembleSuffix("服务服务装配构件"),
	businessComponentSuffix("页面渲染构件"),

	/**
	 * 构件插入类型
	 */
	businessComponentType("0"),
	pageFlowSystemComponentType("1"),
	serviceAssembleType("2"),

//	businessFlowComponent("业务逻辑流构件"),

	pageBaseComponent("页面基础组件", pageComponent.name()),

	pageCombineComponent("页面组合组件", pageComponent.name()),

	data("数据对象", object.name()),

	service("对象服务", object.name()),

	role("角色", object.name()),

	pm("作业流"),

	pageFlowBaseComponent("页面逻辑流基础构件", pageFlowComponent.name()),
	pageFlowSystemComponent("页面逻辑流系统构件", pageFlowComponent.name());





	private String value;

	private String belong;

	ResourceTypeEnums(String value) {
		this(value, "");
	}

	ResourceTypeEnums(String value, String belong) {
		this.value = value;
		this.belong = belong;
	}
    public static ResourceTypeEnums findByName(String name) {
		ResourceTypeEnums[] resourceTypeEnums = ResourceTypeEnums.values();
		for (ResourceTypeEnums enums : resourceTypeEnums) {
			if (enums.name().equals(name)) {
				return enums;
			}
		}
		return null;
	}

	public static List<ResourceTypeEnums> findAllByPid(ResourceTypeEnums enums) {
		return findAllByPid(enums.name());
	}

	public static List<ResourceTypeEnums> findAllByPid(String belong) {
		List<ResourceTypeEnums> res = new ArrayList<>();
		ResourceTypeEnums[] resourceTypeEnums = ResourceTypeEnums.values();
		for (ResourceTypeEnums enums : resourceTypeEnums) {

			if (enums.getBelong().equals(belong)) {
				res.add(enums);
			}
		}
		return res;
	}
}
