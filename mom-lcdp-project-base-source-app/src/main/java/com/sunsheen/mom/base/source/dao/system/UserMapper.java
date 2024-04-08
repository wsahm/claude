package com.sunsheen.mom.base.source.dao.system;


import com.sunsheen.mom.base.source.pojo.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface UserMapper {
    //用ID查找用户
    User findByUserID(@Param("userid") String userid);

    //用账号查找用户
    User findByAccount(@Param("account") String account);

    //根据用户名称获取用户列表
    List<User> getUserList(Map param);

    //根据用户ID获取用户的账号
    List<String> getMembersAccount(Map param);

    //根据工程ID获取用户的工作空间
    String getUserWorkSpace(Map param);

    //根据工程ID获取项目组的成员列表
    List<Map> getMembersByProj(Map param);

    int addUser(User user);

    int updateUsericon(@Param("userid") String userid, @Param("usericon") String usericon);

    int deleteUserByUserid(List<String> idList);

    int deleteUserRoleByUserid(List<String> idList);

    int updateUserByUserid(User user);

    int resetUserPassword(@Param("userid") String userid, @Param("password") String password);

    Integer getUserRoleByUserRole(Map<String, Object> paramMap);

    int addUserRole(Map<String, Object> paramMap);

    int deleteUserRole(Map<String, Object> paramMap);

    List<User> findByCondition(Map<String, Object> paramMap);
}
