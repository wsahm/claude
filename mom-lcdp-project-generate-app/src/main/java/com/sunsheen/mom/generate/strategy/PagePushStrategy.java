package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;

import java.util.List;

/**
 * 页面发布策略
 * @author ws
 */
public interface PagePushStrategy {
    /**
     * 发布页面
     *
     * @param projectName
     * @param publishDtos
     * @param commitMsg
     * @param type 1提交并构建 2只提交
     */
    void push(String projectName, List<ProjectPublishDto> publishDtos, String commitMsg, int type);
}
