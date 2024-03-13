package com.sunsheen.mom.generate.pojo.enums;

public enum HealthEnums {

    PM("作业流系统"), BASE_SERVICE("核格基础服务"), TASK_PANEL("任务面板");

    private String value;

    HealthEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

}
