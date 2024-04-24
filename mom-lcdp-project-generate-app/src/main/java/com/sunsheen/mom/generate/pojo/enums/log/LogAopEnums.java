/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums.log;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
public enum LogAopEnums {
	BEFORE("before"), AFTER("after");

	private String value;

	LogAopEnums(String value) {
		this.value = value;
	}

	public String getValue() {
		return this.value;
	}
}
