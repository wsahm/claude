package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.Role;

import java.util.List;
import java.util.Map;

public interface RoleMapper {
    //根据用户查找关联的角色
    List<Role> getRolesByUser(String account);

    List<Role> getRoleAll();
    Role findByCode(String code);
    int addRole(Role role);
    int deleteRoleById(List<String> idList);
    int deleteRoleModuleByRoleId(List<String> idList);
    int deleteRoleFuncByRoleId(List<String> idList);
    int deleteUserRoleByRoleId(List<String> idList);
    int updateRoleById(Role role);
    int addRoleModule(List<Map<String, String>> paramList);
    int deleteRoleModule(List<Map<String, Object>> paramList);
    int deleteRoleModuleFunc(List<Map<String, Object>> paramList);
    int findRoleFuncByRoleId(String roleId);
    int addRoleFunc(List<Map<String, String>> paramList);
    int findRoleModuleByRoleId(String roleId);
    String getModPidByModId(String modId);
    int deleteRoleFunc(List<Map<String, Object>> paramList);
    List<Role> findByCondition(Map<String, Object> paramMap);
    List<String> findFuncPurviewIdByCondition(String modId, String roleId);
    List<String> findSubModIdByModId(String modId);
    List<String> findModuleFuncIdByCondition(String modId);
}
