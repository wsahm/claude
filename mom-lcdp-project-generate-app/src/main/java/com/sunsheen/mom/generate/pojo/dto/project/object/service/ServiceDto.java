package com.sunsheen.mom.generate.pojo.dto.project.object.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceDto {

    @Schema(title = "物质编码")
    private String code;

    @Schema(title = "中文名字")
    private String name;

    @Schema(title = "引用的接口应用code")
    private String appCode;

    @Schema(title = "绑定真实服务")
    private String bind;

    @Schema(title = "描述")
    private String describe;

    @Schema(title = "类型:内部接口/外部接口(in/out)")
    private String type;

    @Schema(title = "属性")
    private List<Attribute> attributes;

    @Schema(title = "创建人")
    private String creator;

    @Schema(title = "创建时间")
    private long createTime;

    @Schema(title = "修改时间")
    private long updateTime;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Attribute {

        private String id;

        @Schema(title = "属性字段")
        private String name;

        @Schema(title = "字段类型")
        private String type;
    }
}
