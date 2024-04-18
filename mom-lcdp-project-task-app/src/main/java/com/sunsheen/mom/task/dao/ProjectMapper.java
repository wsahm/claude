package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.dto.PortalProject;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

@Mapper
public interface ProjectMapper extends BaseMapper<PortalProject> {
}
