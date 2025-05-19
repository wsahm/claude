package com.sunsheen.mom.generate.pojo.dto.project.node;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CopyTargetDto {

	@Schema(title = "目标直接父级物质编码")
	private String belong;
	
	@Schema(title = "目标工程，现未使用")
	private String projectName;
}
