/**
 * 
 */
package com.sunsheen.mom.generate.pojo.enums;

import lombok.Getter;

/**
 * @Date 2025年7月31日
 * @Author zhengfan
 */
@Getter
public enum DeployEnums {
	BACKEND("backend", "后端"),
	FRONT("front", "前端"),
	ALL("all", "全部");
	
	private String code;
	
	private String name;

	/**
	 * @param code
	 * @param name
	 */
	private DeployEnums(String code, String name) {
		this.code = code;
		this.name = name;
	}

	
	
	
}
