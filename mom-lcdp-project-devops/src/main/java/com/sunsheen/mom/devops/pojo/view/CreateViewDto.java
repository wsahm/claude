package com.sunsheen.mom.devops.pojo.view;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sunsheen.mom.devops.pojo.enums.JenkinsCreateViewEnums;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateViewDto {
    private String name;
    private String json;
    private String Submit = "";
    private JenkinsCreateViewEnums mode;

    public CreateViewDto(String name, JenkinsCreateViewEnums mode) {
        this.name = name;
        this.mode = mode;
    }
}
