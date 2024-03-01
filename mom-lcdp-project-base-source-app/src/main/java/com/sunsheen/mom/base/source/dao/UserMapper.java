package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.User;

import java.util.List;
import java.util.Map;

public interface UserMapper {
    //用ID查找用户
    User findByUserID(String userid);
    //用账号查找用户
    User findByAccount(String account);
    //根据用户名称获取用户列表
    List<User> getUserList(Map param);
    //根据用户ID获取用户的账号
    List<String> getMembersAccount(Map param);
    //根据工程ID获取用户的工作空间
    String getUserWorkSpace(Map param);
    //根据工程ID获取项目组的成员列表
    List<Map> getMembersByProj(Map param);

    int addUser(User user);
    int updateUsericon(String userid, String usericon);
    int deleteUserByUserid(List<String> idList);
    int deleteUserRoleByUserid(List<String> idList);
    int updateUserByUserid(User user);
    int resetUserPassword(String userid, String password);
    Integer getUserRoleByUserRole(Map<String, Object> paramMap);
    int addUserRole(Map<String, Object> paramMap);
    int deleteUserRole(Map<String, Object> paramMap);
    List<User> findByCondition(Map<String, Object> paramMap);
}
