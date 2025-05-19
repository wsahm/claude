/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums;

import lombok.Getter;

/**
 * @author zhengfan
 * @date 2025年5月19日
 */
@Getter
public enum DataModelUpdateEnums {

	COVER("cover", "覆盖文件"), ADD("add", "新增文件");

	private String code;

	private String value;

	/**
	 * @param code
	 * @param value
	 */
	private DataModelUpdateEnums(String code, String value) {
		this.code = code;
		this.value = value;
	}

	public static boolean exist(String code) {
		DataModelUpdateEnums[] data = DataModelUpdateEnums.values();
		for (DataModelUpdateEnums item : data) {
			if (item.getCode().equals(code)) {
				return true;
			}
		}
		return false;
	}

}
