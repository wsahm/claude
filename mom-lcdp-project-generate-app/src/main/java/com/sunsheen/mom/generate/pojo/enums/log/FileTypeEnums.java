/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums.log;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
public enum FileTypeEnums {
	PROJECT("工程", "project"), WEB("前端配置", "web"), SCENE("场景", "scene"), SCENEUNIT("场景单元", "scene_unit"),
	PAGE("页面", "page"), PAGELOGIC("页面逻辑流", "page_logic");

	private String name;
	private String value;

	private FileTypeEnums(String name, String value) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return name;
	}
	
	public String getValue() {
		return value;
	}

}
