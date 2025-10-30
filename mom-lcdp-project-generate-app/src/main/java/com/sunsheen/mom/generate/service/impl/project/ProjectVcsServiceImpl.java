package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.exception.DasException;
import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.VcsUrlDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectVcsService;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;

import jakarta.annotation.Resource;

@Slf4j
@Service
public class ProjectVcsServiceImpl implements ProjectVcsService {
    @Resource
    private RepositoryBranchService repositoryBranchService;
    @Resource
    private RepositoryCodeService repositoryCodeService;
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private GogsProperties gogsProperties;

    @Override
    public Restful<String> getBranch(String projectName, String type) {
        String repoPath = getRepoPath(projectName, type);
        return repositoryCodeService.getCurrentBranch(repoPath, "");
    }

    @Override
    public Restful<List<BranchListDto>> getAllBranch(String projectName, String type) {
        String repoPath = getRepoPath(projectName, type);
        return repositoryBranchService.getBranchList(repoPath, "");
    }

    @Override
    public void createBranch(String projectName, String type, String branchName) {
        pull(projectName, type);
        String repoPath = getRepoPath(projectName, type);
        repositoryBranchService.createLocal(repoPath, "", branchName);
        repositoryBranchService.create(repoPath, "", branchName, branchName);
    }

    @Override
    public void deleteBranch(String projectName, String type, String branchName) {
        pull(projectName, type);
        String repoPath = getRepoPath(projectName, type);
        repositoryBranchService.deleteLocal(repoPath, "", branchName);
        try {
            repositoryBranchService.delete(repoPath, "", branchName);
        }catch (Exception e) {
            log.error("删除工程[{}]本地分支[{}]失败", projectName, branchName, e);
        }
        switchBranch(projectName, type, "master");
    }

    @Override
    public void push(String projectName, String type, String commitMsg) {
        String repoPath = getRepoPath(projectName, type);
        commit(projectName, type, commitMsg);
        pull(projectName, type);
        repositoryCodeService.push(repoPath, "");
    }

    @Override
    public void pull(String projectName, String type) {
        String repoPath = getRepoPath(projectName, type);
        Restful pullRestful = repositoryCodeService.pull(repoPath, "");
        if (Restful.CODE_OK != pullRestful.getCode()) {
            throw new DasException(pullRestful.getMsg());
        }
    }

    @Override
    public void commit(String projectName, String type, String commitMsg) {
        String repoPath = getRepoPath(projectName, type);
        Restful<Commit> restful = repositoryCodeService.commit(repoPath, "", commitMsg);
        if (restful.getCode() == Restful.CODE_ERROR) {
            throw new BusinessException(restful.getMsg());
        }
    }

    @Override
    public void switchBranch(String projectName, String type, String branchName) {
        String repoPath = getRepoPath(projectName, type);
        Restful<?> restful = repositoryBranchService.switchBranch(repoPath, "", branchName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            throw new BusinessException(restful.getMsg());
        }
    }

    @Override
    public Restful<VcsUrlDto> getVcsUrl(String projectName) {
        String frontName = StringFactory.getProjectFrontName(projectName);
        String backendName = StringFactory.getProjectBackendName(projectName);
        VcsUrlDto vcsUrlDto = new VcsUrlDto();
        vcsUrlDto.setFront(gogsProperties.getProxyUrl(), gogsProperties.getOrgName(),
                frontName, getBranch(projectName, "0").getData());
        vcsUrlDto.setBackend(gogsProperties.getProxyUrl(), gogsProperties.getOrgName(),
                backendName, getBranch(projectName, "1").getData());
        return Restful.okWithData(vcsUrlDto);
    }

    /**
     * 获取仓库路径
     * @param projectName
     * @param type
     * @return
     */
    private String getRepoPath(String projectName, String type) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectPath = StringFactory.getProjectFrontName(projectName);
        if ("1".equals(type)) {
            projectPath = StringFactory.getProjectBackendName(projectName);
        }
        File file = Paths.get(rootPath, projectName, projectPath).toFile();
        if (!file.exists()) {
            throw new DasException("项目不存在");
        }
        return file.getAbsolutePath();
    }
}
