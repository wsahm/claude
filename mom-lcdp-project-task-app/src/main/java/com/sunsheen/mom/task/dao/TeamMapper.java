package com.sunsheen.mom.task.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeamMapper {
    List<String> getUserAccountByProjectId(String projectId);
    int addProjectMember(@Param("id") String id, @Param("projectId") String projectId, @Param("userAccount") String userAccount);
    int deleteProjectMemberById(String id);
}
