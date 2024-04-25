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
}
