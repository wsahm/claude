/**
 *
 */
package com.sunsheen.mom.generate.pojo.enums.web;

import java.util.ArrayList;
import java.util.List;

import com.sunsheen.mom.generate.pojo.dto.view.ViewDto;

/**
 * @author zhengfan
 * @date 2024年4月10日
 */
public enum DisplayEnums {
	SINGLE("single", "单页面"), MULTI("multi", "多页面");

	private String name;
	private String value;

	DisplayEnums(String value, String name) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return this.name;
	}

	public String getValue() {
		return this.value;
	}

	public static List<ViewDto> all() {
		List<ViewDto> result = new ArrayList<>();
		for (DisplayEnums displayEnums : allEnums()) {
			ViewDto viewDto = new ViewDto();
			viewDto.setCode(displayEnums.getValue());
			viewDto.setName(displayEnums.getName());
			result.add(viewDto);
		}
		return result;
	}

	private static List<DisplayEnums> allEnums() {
		List<DisplayEnums> result = new ArrayList<>();
		result.add(SINGLE);
		result.add(MULTI);
		return result;
	}
}
