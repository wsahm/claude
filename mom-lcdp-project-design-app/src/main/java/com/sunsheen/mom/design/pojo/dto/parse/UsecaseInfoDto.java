package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UsecaseInfoDto {
//    @JsonProperty("业务用例名称")
    private String name;
//    @JsonProperty("测试用例编号")
    private String code;
//    @JsonProperty("用例描述")
    private String description;
//    @JsonProperty("执行角色")
    private String role;
//    @JsonProperty("前置条件")
    private String precondition;
    @JsonProperty("businessEvent")
    private String event;
    @JsonProperty("mainProcessDescription")
    private String main;
    @JsonProperty("extensionProcessDescription")
    private String branch;
//    @JsonProperty("异常过程描述")
    private String exception;
    @JsonProperty("businessRule")
    private String rule;
    @JsonProperty("businessObject")
    private String object;
    @JsonProperty("annotation")
    private String note;
}
