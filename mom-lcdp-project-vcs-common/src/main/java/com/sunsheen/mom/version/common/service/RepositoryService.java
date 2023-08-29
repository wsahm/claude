package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;

import java.nio.file.Path;

public interface RepositoryService {

    /**
     * 创建远程仓库
     *
     * @return
     */
    Restful createRepos(GogsCreateReposPo gogsCreateReposPo);


    Restful delRepos(String repoName);


    /**
     * 创建仓库钩子
     *
     * @return
     */
    Restful createHooks(String repoName, GogsCreateHooksPo gogsCreateHooksPo);

    /**
     * 初始化本地项目
     *
     * @return
     */
    Restful initGitDir(Path path);

    /**
     * 关联远程仓库
     *
     * @return
     */
    Restful relRemoteRepo(Path projectPath, String cloneUrl);

    /**
     * 首次同步代码
     *
     * @return
     */
    Restful initCommit(Path localPath, String cloneUrl);
}
