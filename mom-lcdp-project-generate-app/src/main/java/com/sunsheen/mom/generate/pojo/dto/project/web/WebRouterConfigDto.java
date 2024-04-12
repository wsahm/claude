package com.sunsheen.mom.generate.pojo.dto.project.web;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月12日
 * 用于出码路由处理的adjust方法
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebRouterConfigDto {

	private boolean isEmpty;
	
	private String component;
	
	private ReactRouterDto reactRouterDto;
	
	public WebRouterConfigDto(String component, ReactRouterDto reactRouterDto) {
		this.component = component;
		this.reactRouterDto = reactRouterDto;
	}
}
