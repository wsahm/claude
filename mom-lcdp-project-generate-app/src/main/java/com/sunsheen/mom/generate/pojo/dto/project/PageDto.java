package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.node.CopyTargetDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageDto {

    @Schema(title = "页面code")
    private String code;

    @Schema(title = "复制的时候使用的属性,复制到的地方")
    private CopyTargetDto copyTarget;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "页面内容文件")
    private PageMetadata.Source pageDto;

    @Schema(title = "中文名称")
    private String name;


}
