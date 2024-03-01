package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncPurview;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncView;
import com.sunsheen.mom.base.source.pojo.entity.Module;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModuleMapper {
    List<Module> getModuleAll();
    List<ModuleFuncView> selectModuleFuncTree(String nodeId);
    Module findByModCode(String modCode);
    int addModule(Module module);
    int updateModImg(String id, String modImg);
    int deleteModuleById(List<String> idList);
    int updateModuleById(Module module);
    List<Module> getModuleByRoleId(String roleId);
    List<ModuleFuncView> findByCondition(Map<String, Object> paramMap);
    List<ModuleFuncPurview> getModuleFuncPurviewByRoleId(String roleId);
    List<ModuleFuncPurview> selectModuleFuncPurviewTree(String nodeId);
}
