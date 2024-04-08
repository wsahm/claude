package com.sunsheen.mom.base.source.dao.system;

import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncPurview;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncView;
import com.sunsheen.mom.base.source.pojo.entity.Module;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModuleMapper {
    List<Module> getModuleAll();

    List<ModuleFuncView> selectModuleFuncTree(@Param("nodeId") String nodeId);

    Module findByModCode(@Param("modCode") String modCode);

    int addModule(Module module);

    int updateModImg(@Param("id") String id, @Param("modImg") String modImg);

    int deleteModuleById(@Param("list") List<String> idList);

    int updateModuleById(Module module);

    List<Module> getModuleByRoleId(@Param("roleId") String roleId);

    List<ModuleFuncView> findByCondition(Map<String, Object> paramMap);

    List<ModuleFuncPurview> getModuleFuncPurviewByRoleId(@Param("roleId") String roleId);

    List<ModuleFuncPurview> selectModuleFuncPurviewTree(@Param("nodeId") String nodeId);
}
