package com.sunsheen.mom.generate.service.impl.vcs;

import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {
    private static final Logger logger = LoggerFactory.getLogger(VcsCodeServiceImpl.class);
    private final RepositoryCodeService repositoryCodeService;

    private final GlobalProperties globalProperties;

    private final ProjectService projectService;

    public VcsCodeServiceImpl(@Nullable RepositoryCodeService repositoryCodeService, GlobalProperties globalProperties,
                              ProjectService projectService) {
        this.repositoryCodeService = repositoryCodeService;
        this.globalProperties = globalProperties;
        this.projectService = projectService;
    }

    @Override
    public Restful push(String projectName, String commitMsg, String account) {
        long start = System.currentTimeMillis();
        Restful compileRestful = projectService.compile(projectName);
        if (compileRestful.getCode() == Restful.CODE_ERROR) {
            return compileRestful;
        }
        if (logger.isDebugEnabled()) {
            logger.debug("出码耗时：" + (System.currentTimeMillis() - start) + "ms");
        }
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        String fullMsg = assembleFullMsg(account, commitMsg);
        Restful<Commit> restful = repositoryCodeService.push(projectPath, projectName, fullMsg);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }

        return Restful.builder().msg("提交代码成功").build();
    }

    /**
     * @param account
     * @return
     */
    private String assembleFullMsg(String account, String commitMsg) {
        CommitHistoryDto commitHistoryDto = new CommitHistoryDto();
        commitHistoryDto.getAuthor().setAccount(account);
        commitHistoryDto.setCommitMsg(commitMsg);

        return JSONUtil.toJsonStr(commitHistoryDto);
    }
}
