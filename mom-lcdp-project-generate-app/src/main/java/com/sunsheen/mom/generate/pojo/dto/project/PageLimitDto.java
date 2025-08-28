/**
 * 
 */
package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.jfids.das.spring.common.pojo.dto.BaseLimitDto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @Date 2025年8月28日
 * @Author zhengfan
 */
@Getter
@Setter
@NoArgsConstructor
public class PageLimitDto extends BaseLimitDto {
	
	private String projectName;

	private String parentCode;
	
	/**
	 * 匹配code与name
	 */
	private String keyword;
	
	/**
	 * 会匹配中文名，都存在name优先级更高
	 */
	private String name;

	private String type;

	private boolean isTree = false;

	/**
	 * @param projectName
	 * @param parentCode
	 * @param name
	 * @param type
	 */
	public PageLimitDto(String projectName, String parentCode, String name, String type) {
		super();
		this.projectName = projectName;
		this.parentCode = parentCode;
		this.name = name;
		this.type = type;
	}
	
	

}
