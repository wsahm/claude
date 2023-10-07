package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectDto
 */
@Data
@AllArgsConstructor
public class ProjectOperateDto {

    @Schema(description = "文件本体")
    private MultipartFile file;

    @Schema(description = "文件别名(中文名字)")
    private String asName;

    @Schema(description = "文件类型", allowableValues = {"java", "react"})
    private String projectType;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "文件夹名")
    private String folder;

    @Schema(description = "处理模式", allowableValues = {"delete", "add", "update", "replace"})
    private String operate;
}
