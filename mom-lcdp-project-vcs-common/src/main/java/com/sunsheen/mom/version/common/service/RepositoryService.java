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
    Restful createRepos(String token, GogsCreateReposPo gogsCreateReposPo);


    Restful delRepos(String token, String userName, String repoName);


    /**
     * 创建仓库钩子
     *
     * @return
     */
    Restful createHooks(String token, String userName, String repoName, GogsCreateHooksPo gogsCreateHooksPo);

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
    Restful relRemoteRepo(String username, String password, Path projectPath, String cloneUrl);

    /**
     * 首次同步代码
     *
     * @return
     */
    Restful initCommit(String username, String password, Path localPath, String cloneUrl);
}
