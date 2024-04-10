/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.web;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年11月9日 用于业务结构图展示
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuConfigDto {
	/**
	 * 路由
	 */
	private String link;
	/**
	 * 名称，汉语
	 */
	private String name;
	/**
	 * 
	 */
	private String key;

	private String icon;

	private List<MenuConfigDto> children;

}
