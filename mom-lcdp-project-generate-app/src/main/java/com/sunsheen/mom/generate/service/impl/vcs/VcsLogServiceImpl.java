/**
 *
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.sunsheen.mom.generate.utils.PathFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitListDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsLogService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;

import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogServiceImpl
 */
@Service
public class VcsLogServiceImpl implements VcsLogService {
    private final GlobalProperties globalProperties;

    private final RepositoryBranchService repositoryBranchService;

    private final String rootPath;

    public VcsLogServiceImpl(GlobalProperties globalProperties, @Nullable RepositoryBranchService repositoryBranchService) {
        this.globalProperties = globalProperties;
        this.repositoryBranchService = repositoryBranchService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful<List<CommitHistoryDto>> getCommitHistory(CommitListDto commitListDto) {
        String projectName = commitListDto.getProjectName();
        String branchName = commitListDto.getBranchName();

        String path = PathFactory.getProjectFrontWork(rootPath, projectName);
        if (commitListDto.getType().equals(2) || commitListDto.getType().equals(4)) {
            path = PathFactory.getProjectBackendWork(rootPath, projectName);
        }

        // 直接显示远程的日志
        branchName = "origin/" + branchName;
        List<CommitHistoryDto> result = new ArrayList<>();
        List<Commit> commits = repositoryBranchService
                .getCommitList(path, projectName, branchName).getData();
        for (Commit commit : commits) {
            CommitHistoryDto commitHistoryDto = convertCommitToCommitHistoryDto(commit);
            result.add(commitHistoryDto);
        }

        if (commitListDto.getPage() == null || commitListDto.getLimit() == null) {
            return Restful.<List<CommitHistoryDto>>builder().code(Restful.CODE_OK).data(result).count(result.size())
                    .build();
        }

        return filterCommitHistoryWithPanation(commitListDto, result);
    }

    /**
     * @param commit
     * @return
     */
    private CommitHistoryDto convertCommitToCommitHistoryDto(Commit commit) {
        CommitHistoryDto commitHistoryDto = new CommitHistoryDto();

        String fullMessage = commit.getMessage();
        if (JSONUtil.isTypeJSONObject(fullMessage)) {
            commitHistoryDto = JSONUtil.toBean(fullMessage, CommitHistoryDto.class);
        } else {
            // 兼容以前的提交
            commitHistoryDto.setCommitMsg(fullMessage);
        }
        commitHistoryDto.setCommitId(commit.getCommitId());
        commitHistoryDto.setCommitTime(commit.getDate());
        return commitHistoryDto;
    }

    /**
     * 分页
     *
     * @param commitListDto
     * @param commitList
     * @return
     */
    private Restful<List<CommitHistoryDto>> filterCommitHistoryWithPanation(CommitListDto commitListDto,
                                                                            List<CommitHistoryDto> commitList) {
        List<CommitHistoryDto> result = new ArrayList<>();
        int page = Math.max(0, commitListDto.getPage() - 1);
        int limit = commitListDto.getLimit();
        int startIndex = page * limit;
        int endIndex = startIndex + limit;
        int count = 0;

        for (CommitHistoryDto commitHistoryDto : commitList) {
            count++;
            if (startIndex < count && endIndex >= count) {
                result.add(commitHistoryDto);
            }
        }
        return Restful.<List<CommitHistoryDto>>builder().code(Restful.CODE_OK).data(result).count(count).build();
    }
}
