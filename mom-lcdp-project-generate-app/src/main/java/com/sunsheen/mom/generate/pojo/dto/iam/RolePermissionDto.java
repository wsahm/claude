package com.sunsheen.mom.generate.pojo.dto.iam;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionDto {

    private String roleId;

    private List<String> permissionGroupId;

    private String typeId;
}
