package com.sunsheen.mom.generate.pojo.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class DownloadResourceDto {
    @Schema(description = "项目名称")
    private String projectName;
    @Schema(description = "资源编码")
    private List<String> resourceCode;
}
