package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageFlowSaveDto {

    @Schema(title = "页面逻辑流的物资编码")
    private String code;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "页面逻辑流内容文件")
    private Map<String, Object> pageDto;
}
