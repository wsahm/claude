package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

@Data
public class JenkinsParamDto {

    private String projectName;

    /**
     * 1代表前端打jar包，2代表后端打jar包，3代表前端打容器包，4代表后端打容器包
     */
    private Integer type;

    /**
     * upload 上传构建包，run自动部署
     */
    private String model;

    private String deployVersion;

    private String gitCommitId;

    private String creator;

    private String description;
}
