package com.sunsheen.mom.generate.pojo.dto.project.object;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataDto {

    @Schema(title = "父级物资编码,如果是新增则为null")
    private String parentCode;

    @Schema(title = "物资编码,如果是新增则为null")
    private String code;

    @Schema(title = "工程名字")
    private String projectName;

    @Schema(title = "数据对象所关联的数据")
    private List<String> reference;

    @Schema(title = "数据对象的详细信息")
    private DataContent data;

    @Data
    public static class DataContent {

        @Schema(title = "物质编码")
        private String code;

        @Schema(title = "中文名字")
        private String name;

        @Schema(title = "描述")
        private String describe;

        @Schema(title = "属性")
        private List<Attribute> attributes;

        @Schema(title = "创建人")
        private String creator;
    }

    @Data
    public static class Attribute {

        private String id;

        @Schema(title = "属性字段")
        private String name;

        @Schema(title = "字段类型")
        private String type;

        @Schema(title = "描述")
        private String description;
    }

}
