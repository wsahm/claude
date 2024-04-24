/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums.log;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
public enum LogOperationEnums {
	ADD("创建", "add"), UPDATE("修改", "update"), RENAME("重命名", "rename"), DEL("删除", "delete");

	private String name;
	private String value;

	private LogOperationEnums(String name, String value) {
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
