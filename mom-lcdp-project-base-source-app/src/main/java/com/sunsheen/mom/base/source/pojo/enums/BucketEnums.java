package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Getter;

@Getter
public enum BucketEnums {
	TEMP_BUCKET("temp"), DOMAIN_BUCKET("domain"), SCENE_BUCKET("scene"), PAGE_BUCKET("page"), SERVICE_BUCKET("service"),
	PAGE_FLOW_BUCKET("pageFlow"), SCENE_UNIT_BUCKET("sceneUnit"), ROLE_BUCKET("role"), DATA_BUCKET("data"),

	SERVICE_ASSEMBLE_BUCKET("serviceAssemble"), PAGE_COMPONENT_BUCKET("pageComponent"),
	PAGE_FLOW_COMPONENT_BUCKET("pageFlowComponent"), BUSINESS_FLOW_COMPONENT_BUCKET("businessFlowComponent"),
	ICON("icon"), BUSINESS_COMPONENT_BUCKET("businessComponent");

	private final String value;

	private BucketEnums(String value) {
		this.value = value;
	}

	public String toString() {
		return this.value;
	}

}
