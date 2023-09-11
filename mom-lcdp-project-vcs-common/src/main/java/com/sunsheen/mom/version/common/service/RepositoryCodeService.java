package com.sunsheen.mom.version.common.service;

import java.util.List;

import org.eclipse.jgit.diff.DiffEntry;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author wutengda
 * 代码接口实现类
 */
public interface RepositoryCodeService {

    /**
     * 拉取
     *
     * @return
     */
    Restful pull(String projectPath, String repositoryName);

    /**
     * 推送
     *
     * @return
     */
    Restful push(String projectPath, String repositoryName, String commitMsg);

    /**
     * 克隆
     *
     * @return
     */
    Restful clone(String projectPath, String repositoryName, boolean isForce);

    /**
     * @return
     */
    default Restful getConflictFiles(String projectPath, String repositoryName) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }

    default Restful getConflictInfo(String projectPath, String repositoryName, List<Object> redisConflictList) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }

    default Restful diffHead(String projectPath, String repositoryName, String conflictPath) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }

    default Restful convertDiffEntry(String projectPath, String repositoryName, DiffEntry diffEntry) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
}
