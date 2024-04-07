/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.task;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月7日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto {
	private String id;

	private String code;

	private String name;

	private String descrip;

	private Integer sequence;
	
	private String belong;

	private String rcode;

	private List<ProjectDto> children;
}
