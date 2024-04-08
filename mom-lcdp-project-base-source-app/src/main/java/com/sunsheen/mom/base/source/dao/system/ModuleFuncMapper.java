package com.sunsheen.mom.base.source.dao.system;

import com.sunsheen.mom.base.source.pojo.entity.ModuleFunc;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModuleFuncMapper {
    List<ModuleFunc> getModuleFuncAll();

    List<ModuleFunc> getModuleFuncByModId(@Param("modId") String modId);

    ModuleFunc findByFuncCode(@Param("funcCode") String funcCode);

    int addModuleFunc(ModuleFunc moduleFunc);

    int deleteModuleFuncById(@Param("list") List<String> idList);

    int deleteRoleFuncByFuncId(@Param("list") List<String> idList);

    int deleteModuleFuncByModId(@Param("list") List<String> idList);

    int deleteRoleModuleByModId(@Param("list") List<String> idList);

    int deleteRoleFuncByModId(@Param("list") List<String> idList);

    int updateModuleFuncById(ModuleFunc moduleFunc);

    List<ModuleFunc> getModuleFuncByRoleId(@Param("roleId") String roleId);

    List<ModuleFunc> findByCondition(Map<String, Object> paramMap);
}
