package com.sunsheen.mom.generate.strategy;

public interface ProjectDeleteStrategy {
    /**
     * 删除项目
     * @param projectName
     * @param creator
     */
    void run(String projectName, String creator);
}
