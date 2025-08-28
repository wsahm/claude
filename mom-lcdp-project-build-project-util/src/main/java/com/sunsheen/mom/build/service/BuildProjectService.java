package com.sunsheen.mom.buildutil.service;

import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectCreateDto;
import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectLimitDto;
import com.sunsheen.mom.buildutil.pojo.dto.ProjectDto;

import java.util.List;

public interface BuildProjectService {
    /**
     * 获取项目列表
     * @param params
     */
    List<ProjectDto> list(BuildProjectLimitDto params);

    /**
     * 删除项目
     * @param projectName
     */
    void delete(String projectName);

    /**
     * 新增项目
     * @param dto
     */
    void create(BuildProjectCreateDto dto);
}
