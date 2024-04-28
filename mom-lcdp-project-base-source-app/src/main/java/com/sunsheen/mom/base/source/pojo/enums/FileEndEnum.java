package com.sunsheen.mom.base.source.pojo.enums;

public enum FileEndEnum {
	/**
	 * 存储如：基础资源库格式的页面元数据
	 */
	INFO(".info"),
	/**
	 * 存储：MOM导入的源文件
	 */
	SOURCE(".src"), RELATIONSHIP(".iml");

	private final String value;

	private FileEndEnum(String value) {
		this.value = value;
	}

	public static FileEndEnum getByValue(String value) {
		for (FileEndEnum fileEndEnum : FileEndEnum.values()) {
			if (value.equals(fileEndEnum.toString())) {
				return fileEndEnum;
			}
		}
		return null;
	}

	public String toString() {
		return this.value;
	}
}
