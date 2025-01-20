package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Getter;

@Getter
public enum BucketEnums {
	TEMP_BUCKET("temp"),
	DOMAIN_BUCKET("domain"),
	SCENE_BUCKET("scene"),
	PAGE_BUCKET("page"),
	SERVICE_BUCKET("service"),
	PAGE_FLOW_BUCKET("pageFlow"),
	SCENE_UNIT_BUCKET("sceneUnit"),
	ROLE_BUCKET("role"),
	DATA_BUCKET("data"),
	PAGE_COMPONENT_BUCKET("pageComponent"),
	PAGE_FLOW_COMPONENT_BUCKET("pageFlowComponent"),
	BUSINESS_FLOW_COMPONENT_BUCKET("businessFlowComponent"),
	ICON("icon"),
	BUSINESS_COMPONENT_BUCKET("businessComponent"),
	SERVICE_FONT_BUCKET("serviceFont");
//    CODING_BUCKET("codingLOGIC"),
//    BUSILOGIC_BUCKET("businessFlow"),
//    SERVCOMP_BUCKET("serviceComponent"),
//    DEVICE_BUCKET("device"),
//    MATERIAL_BUCKET("material"),
//    METHOD_BUCKET("method"),
//    ENVIRONMENT_BUCKET("environment"),
//    NPM_BUCKET("npm"),
//    COMP_TYPE_BUCKET("comp"),
//    USER_ICON_BUCKET("usericon"),
//    DATA_MODEL("datamodel");

	private final String value;

	private BucketEnums(String value) {
		this.value = value;
	}

	public String toString() {
		return this.value;
	}

}
