package com.sunsheen.mom.base.source.pojo.enums;

public enum ResourceTypeEnums {

	domain("域"),

	subDomain("子域"),

	scene("场景"),

	sceneUnit("场景单元"),

	page("页面"),

	pageFlow("页面逻辑流"),

	object("对象"),

	pageComponent("页面组件"),

	pageFlowComponent("页面逻辑流构件"),

	businessComponent("业务构件"),

	businessFlowComponent("业务逻辑流构件"),

	ServiceFont("服务装配");

	private String value;

	ResourceTypeEnums(String value) {
		this.value = value;
	}

	public String getValue() {
		return this.value;
	}
}
