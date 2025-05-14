package com.sunsheen.mom.devops.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * jenkins构建状态枚举
 * @author wensong
 */

@Getter
@AllArgsConstructor
public enum JenkinsBuildStatusEnums {
    SUCCESS("SUCCESS"),
    FAILURE("FAILURE"),
    UNSTABLE("UNSTABLE"),
    ABORTED("ABORTED"),
    UNKNOWN("UNKNOWN"),
    AWAIT("AWAIT"),
    BUILD("BUILD");

    private final String status;
}
