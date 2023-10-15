package com.sunsheen.mom.generate.pojo.enums.code;

public enum SubDomainEnums {

    //资源管理
    resource("ZYGL"),
    //定义管理
    definition("DYGL"),
    //分派
    assign("FPXX"),
    //跟踪
    track("GZXX"),
    //数据收集
    data_collection("SJSJ"),
    //分析
    analyze("FXXX"),
    //详细调度
    scheduling("XXDD"),
    //执行管理
    execute("ZXGL");

    private String value;

    SubDomainEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
