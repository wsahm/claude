package com.sunsheen.mom.base.source.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessComponentDto {
	private String id;
	
	private String groupId;

	private String artifactId;

	private String version;

	private List<BusinessComponentItem> components;

}