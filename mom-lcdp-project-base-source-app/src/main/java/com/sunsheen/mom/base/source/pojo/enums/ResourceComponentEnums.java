package com.sunsheen.mom.base.source.pojo.enums;

import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum ResourceComponentEnums {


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
	serviceAssembleType("2");


	private String value;

	private String belong;

	ResourceComponentEnums(String value) {
		this(value, "");
	}

	ResourceComponentEnums(String value, String belong) {
		this.value = value;
		this.belong = belong;
	}
	@Getter
	public enum ResourceComponentType {
		resourceCompPage(businessComponentType.value, "页面渲染业务构件"),
		resourceCompFlow(pageFlowSystemComponentType.value, "页面逻辑业务构件"),
		resourceCompAssemble(serviceAssembleType.value, "服务接口业务构件");

		private String code;
		private String desc;

		ResourceComponentType(String code, String desc) {
			this.code = code;
			this.desc = desc;
		}
		public static ResourceComponentType findByCode(String code) {
			for (ResourceComponentType compEnum : ResourceComponentType.values()) {
				if (compEnum.getCode().equals(code)) {
					return compEnum;
				}
			}
			return null;
		}
	}

}
