/**
 *
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;
import java.util.List;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsBranchService;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl todo 未来分支操作时，通过git自身的日志id与文件日志id对应，将对应分支提交文件编写出来
 */
@Service
public class VcsBranchServiceImpl implements VcsBranchService {
    private final RepositoryBranchService repositoryBranchService;

    private final GlobalProperties globalProperties;

    public VcsBranchServiceImpl(@Nullable RepositoryBranchService repositoryBranchService, GlobalProperties globalProperties) {
        this.repositoryBranchService = repositoryBranchService;
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful<List<BranchListDto>> getBranchList(String projectName) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        Restful<List<BranchListDto>> branchListRestful = repositoryBranchService.getBranchList(projectPath,
                projectName);

        return branchListRestful;
    }
}
