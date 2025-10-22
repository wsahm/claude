package com.sunsheen.mom.generate.service.impl.vcs;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import com.sunsheen.mom.generate.service.VcsBranchService;
import com.sunsheen.mom.generate.strategy.PagePushStrategy;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VcsBranchServiceImpl implements VcsBranchService {
    @Resource
    private RepositoryBranchService repositoryBranchService;
    @Resource
    private RepositoryCodeService repositoryCodeService;
    @Resource(name = ProjectConstants.ROOT_PATH)
    private String rootPath;
    @Override
    public Restful<List<BranchListDto>> getAllBranch(String projectName, Integer type) {
        String repoPath = getRepoPath(projectName, type);
        return repositoryBranchService.getBranchList(repoPath, "");
    }

    @Override
    public void commit(CommitDto dto) {
        String projectName = dto.getProjectName();
        String commitMsg = dto.getCommitMsg();
        CommitHistoryDto historyDto = new CommitHistoryDto();
        historyDto.setCommitMsg(commitMsg);
        JWTPayload jwtPayload = JWTUtil.getJwtPayload();
        CommitHistoryDto.Author author = new CommitHistoryDto.Author();
        author.setAccount(jwtPayload.getAccount());
        historyDto.setAuthor(author);
        commitMsg = JSON.toJSONString(historyDto);
        List<ProjectPublishDto> publishDtos = dto.getPublishDtos();
        if (dto.getType().equals(1)) {
            ProjectTypeEnums projectType = ProjectUtil.getProjectType(projectName);
            PagePushStrategy strategy = SpringContextUtil.getBean("push-page-" + projectType.getType(), PagePushStrategy.class);
            strategy.push(projectName, publishDtos, commitMsg, 2);
            return;
        }
        String repoPath = getRepoPath(projectName, dto.getType());
        Restful<Commit> restful = repositoryCodeService.commitAndPush(repoPath, "", commitMsg);
    }

    private String getRepoPath(String projectName, Integer type) {
        String path = PathFactory.getProjectFrontWork(rootPath, projectName);
        if (type.equals(2) || type.equals(4)) {
            path = PathFactory.getProjectBackendWork(rootPath, projectName);
        }
        return path;
    }
}
