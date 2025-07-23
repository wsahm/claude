package com.sunsheen.mom.generate.pojo.dto;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;

//import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PageComponentDto {

    @Schema(title = "项目名称")
    private String projectName;

    @Schema(title = "业务域组件所在域")
    private String domainCode;

    @Schema(title = "页面code")
    private String pageCode;

    @Schema(title = "业务组件的code")
    private String code;

    @Schema(title = "业务组件的name")
    private String name;

    @Schema(title = "上传类型")
    private String type;

    @Schema(title = "业务组件的内容")
    private PageComponentsMetadata component;

    @Schema(title = "业务组件的图片")
    private String img;

    @Schema(title = "业务组件所关联的组件")
    private List<String> refComponents;

    @Schema(title = "所属分类id")
    private String categoryId;

//    @Schema(title = "业务组件所关联的页面逻辑流")
//    private List<String> pageFlows;

}
