package com.sunsheen.mom.buildutil.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class BuildProjectCreateDto {
    @Schema(description = "项目名称")
    private String projectName;
    @Schema(description = "项目别名")
    private String projectAsName;
    @Schema(description = "项目文件，MAVEN项目压缩包")
    private MultipartFile file;
}
