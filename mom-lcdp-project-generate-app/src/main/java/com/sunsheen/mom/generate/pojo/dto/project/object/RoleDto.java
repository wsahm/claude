package com.sunsheen.mom.generate.pojo.dto.project.object;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleDto {

    @Schema(title = "父级的物资编码,如果是新增则为null")
    private String parentCode;

    @Schema(title = "物资编码,如果是新增则为null")
    private String code;

    @Schema(title = "工程名字")
    private String projectName;

    @Schema(title = "角色所关联的数据")
    private List<String> reference;

    @Schema(title = "角色详细信息")
    private RoleContent role;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RoleContent {

        @Schema(title = "物质编码")
        private String code;

        @Schema(title = "中文名字")
        private String name;

        @Schema(title = "描述")
        private String describe;

        @Schema(title = "创建人")
        private String creator;

        @Schema(title = "创建时间")
        private long createTime;

        @Schema(title = "修改时间")
        private long updateTime;
    }
}
