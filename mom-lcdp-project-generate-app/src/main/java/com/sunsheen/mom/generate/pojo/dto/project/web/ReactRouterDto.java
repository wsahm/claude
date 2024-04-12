package com.sunsheen.mom.generate.pojo.dto.project.web;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月12日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReactRouterDto {
	private String path;
	
	private String component;
	
	private List<ReactRouterDto> children;
	
	public ReactRouterDto(String path, String component) {
		this.path = path;
		this.component = component;
	}

}
