package com.sunsheen.mom.devops.pojo.queue;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class JenkinsLastBuildDto {
    /**
     * 构建使用的git hash
     */
    private List<String> commitIds;
    /**
     * 构建的结果
     */
    private String result;
    /**
     * 是否构建中
     */
    private Boolean status;
}
