package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface TeamService {
    // 获取项目成员
    Result getProjectMembers(String projectId, Integer page, Integer limit);
    // 获取所有用户
    Result getUserList(Integer page, Integer limit);
    // 根据账号获取用户
    Result getUserByAccount(String account);
    // 获取角色
    Result getRoleList(Integer page, Integer limit);
    // 获取权限组
    Result getPermissionGroupList(Integer page, Integer limit);
    // 添加项目成员
    Result addProjectMembers(Map<String, Object> paramMap);
    // 删除项目成员
    Result deleteProjectMemberById(String id);
}
