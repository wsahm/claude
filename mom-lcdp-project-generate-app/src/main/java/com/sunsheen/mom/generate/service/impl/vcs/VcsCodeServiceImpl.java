package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.service.VcsLogService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {
    private final RepositoryCodeService repositoryCodeService;

    private final GlobalProperties globalProperties;

    private final VcsLogService vcsLogService;
    
    private final ProjectService projectService;

    public VcsCodeServiceImpl(RepositoryCodeService repositoryCodeService, GlobalProperties globalProperties,
                              VcsLogService vcsLogService,ProjectService projectService) {
        this.repositoryCodeService = repositoryCodeService;
        this.globalProperties = globalProperties;
        this.vcsLogService = vcsLogService;
        this.projectService = projectService;
    }

    @Override
    public Restful push(String projectName, String commitMsg, String token) {

    	Restful compileRestful = projectService.compile(projectName);
    	if (compileRestful.getCode() == Restful.CODE_ERROR) {
    		 return Restful.builder().code(Restful.CODE_ERROR).msg("出码失败").build();
    	}
    	
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        Restful<Commit> restful = repositoryCodeService.push(projectPath, projectName, commitMsg);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送代码失败").build();
        }
        // 增加日志
        return vcsLogService.addCommit(projectPath, projectName, token, restful.getData());
    }
}
