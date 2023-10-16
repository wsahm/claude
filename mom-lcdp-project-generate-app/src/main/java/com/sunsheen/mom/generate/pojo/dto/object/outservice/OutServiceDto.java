package com.sunsheen.mom.generate.pojo.dto.object.outservice;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OutServiceDto {

    @Schema(description = "唯一ID")
    private String id;

    @Schema(description = "文件名")
    @JSONField(name = "full_path")
    private String fullPath;

    @Schema(title = "物质编码")
    private String name;

    @Schema(title = "中文名字")
    @JSONField(name = "as_name")
    private String asName;

    @Schema(title = "是否选中")
    @JSONField(name = "selected")
    private boolean selected;

    @Schema(title = "绑定真实服务")
    private String bind;

    @Schema(title = "描述")
    private String describe;

    @Schema(title = "属性")
    private List<Attribute> attributes;

    @Schema(title = "创建人")
    @JSONField(name = "create_user_id")
    private String createUserId;

    @Schema(title = "创建时间")
    @JSONField(name = "create_time")
    private long createTime;

    @Schema(title = "修改时间")
    @JSONField(name = "update_time")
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
