/**
 *
 */
package com.sunsheen.mom.base.source.pojo.enums;

/**
 * @author zhengfan
 * @date 2024年12月18日
 */
public enum ResourceOriginEnums {
	WEB("MOM低代码平台网页版", "web"),

	PC("MOM低代码平台专业版", "pc");
	
	private String name;
	private String value;

	ResourceOriginEnums(String name, String value) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return this.name;
	}
	
	public String getValue() {
		return this.value;
	}
}
