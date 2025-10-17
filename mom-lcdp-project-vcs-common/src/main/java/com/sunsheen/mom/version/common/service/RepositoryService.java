package com.sunsheen.mom.version.common.service;

import java.nio.file.Path;
import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;

public interface RepositoryService {

	/**
	 * 创建远程仓库
	 *
	 * @return
	 */
	Restful<ReposDto> createRepos(GogsCreateReposPo gogsCreateReposPo);
	
	Restful<ReposDto> findRepo(String repositoryName);
	
	Restful<ReposDto> findRepo(String repositoryName, String owner);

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
	 * 判断加入的群组中是否存在该仓库
	 * @param repoName 仓库名
	 * @param orgName 群组名
	 */
	Restful<Boolean> isReposExistInOrg(String repoName, String orgName);

	/**
	 * 删除仓库
	 *
	 * @param repoName
	 * @return
	 */
	Restful<?> delRepos(String repoName);

	/**
	 * 删除指定群组或者用户下的仓库
	 * @param repoName
	 * @param orgName
	 * @return
	 */
	Restful delOrgRepos(String repoName, String orgName);
	
	Restful<Boolean> exist(String repoName, GogsCreateHooksPo gogsCreateHooksPo);

	/**
	 * 创建仓库钩子
	 *
	 * @return
	 */
	Restful createHooks(String repoName, GogsCreateHooksPo gogsCreateHooksPo);

	/**
	 * 创建指定群组或者用户下的仓库钩子，前提是加入了该仓库
	 * @param repoName 仓库名
	 * @param orgName 群组名
	 * @param gogsCreateHooksPo 钩子参数
	 * @return
	 */
	Restful createOrgHooks(String repoName, String orgName, GogsCreateHooksPo gogsCreateHooksPo);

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
     * 获取远程仓库地址
     * @param projectPath
     * @return
     */
    Restful<String> getRemoteUrl(Path projectPath, String remoteName);
}
