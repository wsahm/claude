package com.sunsheen.mom.version.gogs.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.sunsheen.mom.common.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.api.GogsApi;
import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RepositoryServiceImpl implements RepositoryService {

	private final static String DIR_DOT_GIT_VALUE = ".git";

	private final GogsApi gogsApi;

	private final GogsProperties gogsProperties;

	private final String token;

	public RepositoryServiceImpl(GogsApi gogsApi, GogsProperties gogsProperties) {
		this.gogsApi = gogsApi;
		this.gogsProperties = gogsProperties;
		this.token = gogsProperties.getToken();
	}

	@Override
	public Restful<ReposDto> createRepos(GogsCreateReposPo gogsCreateReposPo) {
		String orgName = StrUtil.blankToDefault(gogsCreateReposPo.getOrgName(), gogsProperties.getOrgName());
		if (StrUtil.isEmpty(orgName)) {
			ResponseEntity<ReposDto> repos = gogsApi.createRepos(token, JSON.toJSONString(gogsCreateReposPo));
			return Restful.<ReposDto>builder().msg("创建成功").data(repos.getBody()).build();
		}
		ResponseEntity<ReposDto> repos = gogsApi.createRepos(token, orgName, JSON.toJSONString(gogsCreateReposPo));
		return Restful.<ReposDto>builder().msg("创建成功").data(repos.getBody()).build();
	}

	@Override
	public Restful<List<ReposDto>> getAllRepos() {
		List<ReposDto> repos = gogsApi.getAllRepos(token);
		return Restful.<List<ReposDto>>builder().data(repos).build();
	}

	@Override
	public Restful<ReposDto> findRepo(String repositoryName) {
		String owner = ObjectUtil.defaultIfBlank(gogsProperties.getOrgName(), gogsProperties.getUsername());

		return findRepo(repositoryName, owner);
	}

	@Override
	public Restful<ReposDto> findRepo(String repositoryName, String owner) {
		if (StrUtil.isEmpty(repositoryName)) {
			return Restful.<ReposDto>builder().code(Restful.CODE_ERROR).data(null).build();
		}
		List<ReposDto> repos = gogsApi.getAllRepos(token);
		for (ReposDto repo : repos) {
			if (repo.getOwner().getUsername().equals(owner) && repo.getName().equals(repositoryName)) {
				return Restful.<ReposDto>builder().data(repo).build();
			}
		}
		return Restful.<ReposDto>builder().code(Restful.CODE_ERROR).data(null).build();
	}

	@Override
	public Restful<Boolean> isReposExist(String repoName) {
		String userName = gogsProperties.getUsername();
		return isReposExistInOrg(repoName, userName);
	}

	@Override
	public Restful<Boolean> isReposExistInOrg(String repoName, String orgName) {
		// 如果没有org，默认配置的用户
		if (StrUtil.isEmpty(orgName)) {
			orgName = gogsProperties.getUsername();
		}
		// 获取该token可以访问到的全部仓库
		List<ReposDto> repos = gogsApi.getAllRepos(token);
		boolean flag = false;
		// 寻找是否有对应的仓库
		for (ReposDto repo : repos) {
			if (repo.getOwner().getUsername().equals(orgName) && repo.getName().equals(repoName)) {
				flag = true;
				break;
			}
		}
		return Restful.<Boolean>builder().data(flag).build();
	}

	@Override
	public Restful delRepos(String repoName) {
		String userName = gogsProperties.getUsername();
		gogsApi.delRepos(token, userName, repoName);
		return Restful.builder().build();
	}

	@Override
	public Restful delOrgRepos(String repoName, String orgName) {
		if (StrUtil.isBlank(orgName)) {
			orgName = gogsProperties.getUsername();
		}
		gogsApi.delRepos(token, orgName, repoName);
		return Restful.okWithData(null);
	}

	@Override
	public Restful<Boolean> exist(String repoName, GogsCreateHooksPo gogsCreateHooksPo) {
		if (gogsCreateHooksPo == null) {
			throw new RuntimeException("钩子配置为空");
		}
		String owner = ObjectUtil.defaultIfBlank(gogsProperties.getOrgName(), gogsProperties.getUsername());
		List<GogsCreateHooksDto> hooks = gogsApi.findHooks(token, owner, repoName);
		for (GogsCreateHooksDto item : hooks) {
			if (item.getType().equals(gogsCreateHooksPo.getType())
					&& item.getConfig().getContentType().equals(gogsCreateHooksPo.getConfig().getContentType())
					&& item.getConfig().getUrl().equals(gogsCreateHooksPo.getConfig().getUrl())
					&& item.isActive() == gogsCreateHooksPo.isActive()
					&& CollUtil.isEmpty(CollUtil.subtract(gogsCreateHooksPo.getEvents(), item.getEvents()))
					) {
				// 存在
				return Restful.<Boolean>builder().data(true).build();
			}
		}
		return Restful.<Boolean>builder().data(false).build();
	}

	@Override
	public Restful<GogsCreateHooksDto> createHooks(String repoName, GogsCreateHooksPo gogsCreateHooksPo) {
		String userName = gogsProperties.getUsername();
		return createOrgHooks(repoName, userName, gogsCreateHooksPo);
	}

	@Override
	public Restful createOrgHooks(String repoName, String orgName, GogsCreateHooksPo gogsCreateHooksPo) {
		// 如果没有orgName，则默认为用户名
		if (StrUtil.isEmpty(orgName)) {
			orgName = gogsProperties.getUsername();
		}
		// 创建Hooks
		ResponseEntity<GogsCreateHooksDto> httpResponse = gogsApi.createHooks(token, orgName, repoName,
				JSON.toJSONString(gogsCreateHooksPo));
		return Restful.<GogsCreateHooksDto>builder().data(httpResponse.getBody()).build();
	}

	@Override
	public Restful initGitDir(Path projectPath) {
		File gitDir = Paths.get(projectPath.toString(), DIR_DOT_GIT_VALUE).toFile();
		if (gitDir.exists()) {
			FileUtil.del(gitDir);
		}
		File projectFile = projectPath.toFile();
		try {
			Git.init().setDirectory(projectFile).call();
		} catch (GitAPIException e) {
			e.printStackTrace();
			return Restful.builder().code(Restful.CODE_ERROR).build();
		}
		return Restful.builder().build();
	}

	@Override
	public Restful relRemoteRepo(Path projectPath, String cloneUrl) {
		try {
			String username = gogsProperties.getUsername();
			String password = gogsProperties.getPassword();
			Repository repository = new FileRepositoryBuilder().readEnvironment()
					.setGitDir(Paths.get(projectPath.toString(), DIR_DOT_GIT_VALUE).toFile()).findGitDir().build();
			StoredConfig config = repository.getConfig();
			config.setString("credential", null, "helper", "store");
			config.setString("remote", "origin", "url", cloneUrl);
			config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
			config.setString("branch", "master", "remote", "origin");
			config.setString("branch", "master", "merge", "refs/heads/master");
			config.setString("user", null, "name", username);
			config.setString("user", null, "user", username);
			config.setString("user", null, "password", password);
			config.setString("user", null, "email", cloneUrl);
			config.save();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return null;
	}

    @Override
    public Restful<String> getRemoteUrl(Path projectPath, String remoteName) {
        String username = gogsProperties.getUsername();
        String password = gogsProperties.getPassword();
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogsProperties.getUrl(), username, "");
        try (Git git = GitUtil.getGit(projectPath.toString(), remoteUrl, username, password)) {
            return Restful.okWithData(GitUtil.getRemotesOrigin(git, remoteName));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }
}
