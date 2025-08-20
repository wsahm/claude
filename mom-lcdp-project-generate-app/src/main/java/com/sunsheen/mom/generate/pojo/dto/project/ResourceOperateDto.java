package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResourceOperateDto {
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 资源编码
     */
    private String resourceCode;
    /**
     * 资源名称
     */
    private String resourceName;
    /**
     * 父级资源编码
     */
    private String parentCode;
    /**
     * 对权限的操作
     */
    private ResourceOperateEnums operate;
}
