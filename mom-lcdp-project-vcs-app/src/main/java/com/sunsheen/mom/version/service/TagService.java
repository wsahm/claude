/**
 *
 */
package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type TagService
 */
public interface TagService {
    /**
     * 发布版本
     *
     * @return
     */
    Restful createRelease(String projectPath, String repositoryName, String tagName, String commitId, String tagMessage);

    /**
     * 删除版本
     *
     * @param account
     * @param repository
     * @param tagName
     * @return
     */
    Restful deleteRelease(String projectPath, String repositoryName, String tagName);

    /**
     * 查看版本列表即tag列表
     *
     * @param account
     * @param repository
     * @return
     */
    Restful getReleaseList(String projectPath, String repositoryName);


}
