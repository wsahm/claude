package com.sunsheen.mom.generate.pojo.enums.code;

public enum DomainEnums {

    //标准
    standard("S"),
    //行业
    industry("I"),
    //专业
    profession("P"),
    //计划运行管理
    plan("JHYX", "计划域"),
    //生产运行管理
    manufacture("SCYX", "生产域"),
    //物流运行管理
    logistics("WLYX", "物流域"),
    //资源运行管理
    resource("ZYYX", "资源域"),
    //质量运行管理
    quality("ZLYX", "质量域");

    private String value;
    private String label;

    DomainEnums(String value) {
        this.value = value;
    }
    DomainEnums(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() {
        return this.value;
    }

    public String getLabel() {
        return this.label;
    }
}
