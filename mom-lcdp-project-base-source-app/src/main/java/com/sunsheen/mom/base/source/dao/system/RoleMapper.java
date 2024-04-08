package com.sunsheen.mom.base.source.dao.system;


import com.sunsheen.mom.base.source.pojo.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface RoleMapper {
    //根据用户查找关联的角色
    List<Role> getRolesByUser(String account);

    List<Role> getRoleAll();

    Role findByCode(@Param("code") String code);

    int addRole(Role role);

    int deleteRoleById(List<String> idList);

    int deleteRoleModuleByRoleId(List<String> idList);

    int deleteRoleFuncByRoleId(List<String> idList);

    int deleteUserRoleByRoleId(List<String> idList);

    int updateRoleById(Role role);

    int addRoleModule(List<Map<String, String>> paramList);

    int deleteRoleModule(List<Map<String, Object>> paramList);

    int deleteRoleModuleFunc(List<Map<String, Object>> paramList);

    int findRoleFuncByRoleId(@Param("roleId") String roleId);

    int addRoleFunc(List<Map<String, String>> paramList);

    int findRoleModuleByRoleId(@Param("roleId") String roleId);

    String getModPidByModId(@Param("modId") String modId);

    int deleteRoleFunc(List<Map<String, Object>> paramList);

    List<Role> findByCondition(Map<String, Object> paramMap);

    List<String> findFuncPurviewIdByCondition(@Param("modId") String modId, @Param("roleId") String roleId);

    List<String> findSubModIdByModId(@Param("modId") String modId);

    List<String> findModuleFuncIdByCondition(@Param("modId") String modId);
}
