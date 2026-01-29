package com.sunsheen.mom.system.pojo;

import lombok.Data;

import java.util.List;

@Data
public class PermissionBatchSaveDto {
    private List<PermissionMenuDto> permissionEntities;
    private String typeName;
}
