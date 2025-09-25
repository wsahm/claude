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
//    @JsonProperty("业务事件")
    private String event;
//    @JsonProperty("主过程描述")
    private String main;
//    @JsonProperty("分支过程描述")
    private String branch;
//    @JsonProperty("异常过程描述")
    private String exception;
//    @JsonProperty("业务规则")
    private String rule;
//    @JsonProperty("涉及的业务对象")
    private String object;
//    @JsonProperty("注释和说明")
    private String note;
}
