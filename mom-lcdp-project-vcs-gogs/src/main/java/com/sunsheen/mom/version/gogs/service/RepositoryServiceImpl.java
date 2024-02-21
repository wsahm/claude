package com.sunsheen.mom.version.gogs.service;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.GogsCreateHooksPo;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.api.GogsApi;
import com.sunsheen.mom.version.gogs.pojo.GogsCreateHooksDto;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Service
public class RepositoryServiceImpl implements RepositoryService {

    private final static String DIR_DOT_GIT_VALUE = ".git";

    private final GogsApi gogsApi;

    private final GogsProperties gogsProperties;

    public RepositoryServiceImpl(GogsApi gogsApi, GogsProperties gogsProperties) {
        this.gogsApi = gogsApi;
        this.gogsProperties = gogsProperties;
    }

    @Override
    public Restful<ReposDto> createRepos(GogsCreateReposPo gogsCreateReposPo) {
        String token = gogsProperties.getToken();
        ResponseEntity<ReposDto> repos = gogsApi.createRepos(token, JSON.toJSONString(gogsCreateReposPo));
        return Restful.<ReposDto>builder().msg("创建成功").data(repos.getBody()).build();
    }

    @Override
    public Restful<List<ReposDto>> getAllRepos() {
        String token = gogsProperties.getToken();
        List<ReposDto> repos = gogsApi.getAllRepos(token);
        return Restful.<List<ReposDto>>builder().data(repos).build();
    }

    @Override
    public Restful<Boolean> isReposExist(String repoName) {
        String token = gogsProperties.getToken();
        String userName = gogsProperties.getUsername();
        List<ReposDto> repos = gogsApi.getAllRepos(token);
        boolean flag = false;
        for (ReposDto repo : repos) {
            if (repo.getOwner().getUsername().equals(userName) && repo.getName().equals(repoName)) {
                flag = true;
                break;
            }
        }
        return Restful.<Boolean>builder().data(flag).build();
    }

    @Override
    public Restful delRepos(String repoName) {
        String token = gogsProperties.getToken();
        String userName = gogsProperties.getUsername();
        gogsApi.delRepos(token, userName, repoName);
        return Restful.builder().build();
    }

    @Override
    public Restful<GogsCreateHooksDto> createHooks(String repoName, GogsCreateHooksPo gogsCreateHooksPo) {
        String token = gogsProperties.getToken();
        String userName = gogsProperties.getUsername();
        ResponseEntity<GogsCreateHooksDto> httpResponse = gogsApi.createHooks(token, userName, repoName, JSON.toJSONString(gogsCreateHooksPo));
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
            Repository repository = new FileRepositoryBuilder().readEnvironment().setGitDir(Paths.get(projectPath.toString(), DIR_DOT_GIT_VALUE).toFile()).findGitDir().build();
            StoredConfig config = repository.getConfig();
            config.setString("credential", null, "helper", "store");
            config.setString("remote", "origin", "url", cloneUrl);
            config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
            config.setString("branch", "master", "remote", "remote");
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
}
