package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;

import java.nio.file.Path;
import java.util.List;

public interface RepositoryService {

    /**
     * 创建远程仓库
     *
     * @return
     */
    Restful createRepos(GogsCreateReposPo gogsCreateReposPo);


    /**
     * 获取所有仓库
     *
     * @return
     */
    Restful<List<ReposDto>> getAllRepos();


    /**
     * 判断仓库是否存在
     *
     * @return
     */
    Restful<Boolean> isReposExist(String repoName);


    /**
     * 删除仓库
     *
     * @param repoName
     * @return
     */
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

}
