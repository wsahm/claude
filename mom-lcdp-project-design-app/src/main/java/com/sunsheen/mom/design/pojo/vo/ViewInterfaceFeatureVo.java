package com.sunsheen.mom.design.pojo.vo;

import lombok.Data;

@Data
public class ViewInterfaceFeatureVo {
    private String id;
    private String name;
    private String description;
    // 交互描述
    private String interactiveDescription;
    // 微服务
    private String microServiceName;
    // 后端
    private String backendServiceName;
    // 实体
    private String entityNames;
}
