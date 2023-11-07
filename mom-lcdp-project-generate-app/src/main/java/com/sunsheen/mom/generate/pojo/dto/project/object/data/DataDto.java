package com.sunsheen.mom.generate.pojo.dto.project.object.data;

import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataDto extends ObjectDto {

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
