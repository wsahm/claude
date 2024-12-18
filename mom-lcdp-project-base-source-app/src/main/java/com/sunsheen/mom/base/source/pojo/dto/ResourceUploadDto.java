package com.sunsheen.mom.base.source.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResourceUploadDto {

	@NotNull
	private MultipartFile file;

	@NotNull
	private String type;

	@NotNull
	private String name;
	
	private String status = ResourceOriginEnums.WEB.getValue();
}
