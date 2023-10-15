package com.sunsheen.mom.generate.pojo.enums.code;

public enum DomainEnums {

    //标准
    standard("S"),
    //行业
    industry("I"),
    //专业
    profession("P"),
    //计划运行管理
    plan("JHYX"),
    //生产运行管理
    manufacture("SCYX"),
    //物流运行管理
    logistics("WLYX"),
    //资源运行管理
    resource("ZYYX"),
    //质量运行管理
    quality("ZLYX");

    private String value;

    DomainEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
