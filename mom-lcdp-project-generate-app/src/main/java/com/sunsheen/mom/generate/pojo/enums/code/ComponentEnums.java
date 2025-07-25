package com.sunsheen.mom.generate.pojo.enums.code;

/**
 * 构件物质编码类型
 */
public enum ComponentEnums {

    //页面组件
    page("PGCP"),
    //页面逻辑流
    page_flow("PLCP"),
    //业务逻辑流
    biz_flow("BLCP"),
    //服务组件
    service("SVCP"),
    /**
     * 业务组件
     */
    business("BSCP"),
    //单个组件
    alone("SICP"),
    //组合组件
    multiple("COCP");

    private String value;

    ComponentEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
