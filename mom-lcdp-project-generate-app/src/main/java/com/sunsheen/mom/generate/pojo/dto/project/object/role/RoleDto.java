package com.sunsheen.mom.generate.pojo.dto.project.object.role;

import com.sunsheen.mom.generate.pojo.dto.project.object.ObjectDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleDto extends ObjectDto {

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
