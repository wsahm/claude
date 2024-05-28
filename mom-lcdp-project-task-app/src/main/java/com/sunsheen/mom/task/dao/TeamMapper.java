package com.sunsheen.mom.task.dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TeamMapper {
    List<String> getUserAccountByProjectId(String projectId);
}
