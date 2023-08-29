/**
 *
 */
package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type RepositoryTagService
 */
public interface RepositoryTagService {
    /**
     * 发布版本
     *
     * @return
     */
    default Restful createRelease(String projectPath, String repository, String tagName, String commitId,
                                  String tagMessage) {
        return null;
    }

    /**
     * 删除版本
     *
     * @return
     */
    default Restful deleteRelease(String projectPath, String repository, String tagName) {
        return null;
    }

    /**
     * 查看版本列表即tag列表
     *
     * @return
     */
    default Restful getReleaseList(String projectPath, String repository) {
        return null;
    }

}
