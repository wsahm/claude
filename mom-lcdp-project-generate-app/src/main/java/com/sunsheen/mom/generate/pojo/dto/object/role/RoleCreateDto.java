package com.sunsheen.mom.generate.pojo.dto.object.role;

import com.sunsheen.mom.generate.pojo.dto.ObjectRoleDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleCreateDto {

    @Schema(title = "绝对路径")
    private String fullPath;

    @Schema(title = "工程名字")
    private String projectName;

    @Schema(title = "角色详细信息")
    private ObjectRoleDto objectRole;
}
