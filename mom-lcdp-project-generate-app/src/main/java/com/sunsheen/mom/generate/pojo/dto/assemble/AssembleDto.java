package com.sunsheen.mom.generate.pojo.dto.assemble;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class AssembleDto {

	@Schema(description = "项目名")
	private String projectName;

	@Schema(description = "文件")
	private MultipartFile file;

}
