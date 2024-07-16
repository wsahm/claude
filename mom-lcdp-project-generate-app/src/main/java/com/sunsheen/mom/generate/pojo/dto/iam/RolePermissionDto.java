package com.sunsheen.mom.generate.pojo.dto.iam;

import lombok.Data;

import java.util.List;

@Data
public class RolePermissionDto {

    private String roleId;

    private List<String> permissionGroupId;

    private String typeId;
}
