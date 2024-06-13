package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.dto.PortalProject;
import com.sunsheen.mom.task.pojo.entity.ProjectInfo;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectMapper extends BaseMapper<PortalProject> {
    // 根据条件查询项目
    List<ProjectInfo> getProjectByCondition(Map<String, Object> param);
    // 根据条件统计项目
    Integer getProjectCountByCondition(Map<String, Object> param);
    // 新增项目
    int insertProject(ProjectInfo projectInfo);
    // 更新项目
    int updateProject(ProjectInfo projectInfo);
    // 归档项目
    int archiveProject(String projectId);
    // 删除项目
    int deleteProjectById(String projectId);
}
