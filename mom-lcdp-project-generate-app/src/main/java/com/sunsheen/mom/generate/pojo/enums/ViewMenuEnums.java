package com.sunsheen.mom.generate.pojo.enums;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ViewMenuEnums {
    ENTERPRISE(ProjectConstants.ENTERPRISE, "企业运营管控"),
    FACTORY_OPERATIONS(ProjectConstants.FACTORY_OPERATIONS, "工厂业务运行"),
    MODEL(ProjectConstants.MODEL, "数据模型管理"),
    VCS(ProjectConstants.VCS, "代码托管"),
    ;
    private String key;
    private String name;
}
