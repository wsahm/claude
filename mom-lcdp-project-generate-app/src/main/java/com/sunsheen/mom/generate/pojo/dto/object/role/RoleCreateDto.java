package com.sunsheen.mom.generate.pojo.dto.object.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleCreateDto {

    @Schema(title = "文件或文件夹的唯一ID标识")
    private String id;

    @Schema(title = "工程名字")
    private String projectName;

    @Schema(title = "角色详细信息")
    private RoleDto role;
}
