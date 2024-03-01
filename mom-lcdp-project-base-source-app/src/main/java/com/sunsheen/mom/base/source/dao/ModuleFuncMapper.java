package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.ModuleFunc;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModuleFuncMapper {
    List<ModuleFunc> getModuleFuncAll();
    List<ModuleFunc> getModuleFuncByModId(String modId);
    ModuleFunc findByFuncCode(String funcCode);
    int addModuleFunc(ModuleFunc moduleFunc);
    int deleteModuleFuncById(List<String> idList);
    int deleteRoleFuncByFuncId(List<String> idList);
    int deleteModuleFuncByModId(List<String> idList);
    int deleteRoleModuleByModId(List<String> idList);
    int deleteRoleFuncByModId(List<String> idList);
    int updateModuleFuncById(ModuleFunc moduleFunc);
    List<ModuleFunc> getModuleFuncByRoleId(String roleId);
    List<ModuleFunc> findByCondition(Map<String, Object> paramMap);
}
