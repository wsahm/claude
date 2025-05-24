/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project;

import java.util.List;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2025年5月24日
 */
@Data
public class PublishDto {
	private String projectName;
	
	private String type;
	
	private List<String> codes;

}
