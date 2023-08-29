package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeService
 */
public interface CodeService {
    /**
     * 拉取
     *
     * @return
     */
    Restful pull(String projectPath, String repository);

    /**
     * 推送
     *
     * @return
     */
    Restful push(String projectPath, String repository, String commitMsg);

    /**
     * 克隆
     *
     * @return
     */
    Restful clone(String projectPath, String repository, boolean isForce);

    /**
     * 查看冲突详情
     *
     * @return
     */
    Restful getConfilict(String projectPath, String repository);

}
