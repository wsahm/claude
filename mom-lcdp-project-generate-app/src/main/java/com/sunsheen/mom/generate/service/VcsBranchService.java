package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitDto;
import com.sunsheen.mom.version.common.pojo.BranchListDto;

import java.util.List;

public interface VcsBranchService {
    /**
     * 获取项目的全部分支
     * @param projectName
     * @param type
     * @return
     */
    Restful<List<BranchListDto>> getAllBranch(String projectName, Integer type);

    /**
     * 提交
     * @param dto
     */
    void commit(CommitDto dto);
}
