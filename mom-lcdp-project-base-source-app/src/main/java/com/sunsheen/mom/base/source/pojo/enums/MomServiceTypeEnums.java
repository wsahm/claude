/**
 *
 */
package com.sunsheen.mom.base.source.pojo.enums;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
public enum MomServiceTypeEnums {
	in("in", "内部接口"), out("out", "外部接口");

	private final String value;
	private final String name;
	
	private MomServiceTypeEnums(String value, String name) {
		this.value = value;
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public String getName() {
		return name;
	}
	
	

}
