package com.sunsheen.mom.generate.pojo.dto.project.node;

import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageFlowDto {

    @Schema(title = "页面逻辑流的物资编码")
    private String code;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "复制的时候使用的属性")
    private CopyTargetDto copyTarget;

    @Schema(title = "页面逻辑流内容文件")
    private PageFlowMetadata.Source pageFlowDto;


}
