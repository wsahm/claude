package com.sunsheen.mom.base.source.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.Data;

/**
 * @author wanfulin
 * @Date 2024.8.15
 */
@Data
public class ComponentLimitDto extends BaseLimitDto {

	private String bucket;
	
	private String code;

	private String id;

	private String type;

    private String industryId = "2";
	
}
