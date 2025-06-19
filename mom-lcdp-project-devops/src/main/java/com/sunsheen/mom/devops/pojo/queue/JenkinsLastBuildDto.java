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
    /**
     * 构建持续时间
     */
    private Long duration = 0L;
    /**
     * 预计持续时间
     */
    private Long estimatedDuration = 0L;
    /**
     * 构建开始时间
     */
    private Long timestamp = 0L;

    public JenkinsLastBuildDto(String result, Boolean status) {
        this.result = result;
        this.status = status;
    }
    public JenkinsLastBuildDto(List<String> commitIds, String result, Boolean status) {
        this.result = result;
        this.status = status;
        this.commitIds = commitIds;
    }
}
