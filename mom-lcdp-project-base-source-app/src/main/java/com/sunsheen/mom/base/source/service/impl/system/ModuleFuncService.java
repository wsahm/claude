package com.sunsheen.mom.base.source.service.impl.system;

import cn.hutool.core.util.IdUtil;

import com.sunsheen.mom.base.source.dao.system.ModuleFuncMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFunc;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ModuleFuncService {
    @Resource
    private ModuleFuncMapper moduleFuncMapper;

    /**
    * @author WZY
    * @describe 获取一个模块的所有功能
    * @params modId
    * @return result || created at 2023/10/27 9:24
    */
    public Result getModuleFuncByModId(String modId) {
        Result result = new Result(500, "查询失败", null);
        try {
            List<ModuleFunc> moduleFuncList = moduleFuncMapper.getModuleFuncByModId(modId);
            if (moduleFuncList != null && !moduleFuncList.isEmpty()) {
                result.setCode(200);
                result.setMsg("查询成功");
                result.setData(moduleFuncList);
            } else {
                result.setCode(200);
                result.setMsg("查询为空");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 判断功能编码是否已存在
    * @params funcCode
    * @return result || created at 2023/10/30 11:07
    */
    public Result isFuncCodeExist(String funcCode) {
        Result result = new Result(500, "查询失败", null);
        try {
            if (moduleFuncMapper.findByFuncCode(funcCode) != null) {
                result.setCode(200);
                result.setMsg("功能编码已被使用");
                result.setData(true);
            } else {
                result.setCode(200);
                result.setMsg("功能编码尚未使用");
                result.setData(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 新增功能
    * @params moduleFunc
    * @return result || created at 2023/10/27 9:28
    */
    public Result addModuleFunc(ModuleFunc moduleFunc) {
        Result result = new Result(500, "新增失败", null);
        String funcCode = moduleFunc.getFuncCode();
        if (moduleFuncMapper.findByFuncCode(funcCode) != null) {
            result.setCode(200);
            result.setMsg("功能编码已被使用");
            return result;
        }
        try {
            moduleFunc.setId(IdUtil.getSnowflakeNextIdStr());
            if (moduleFuncMapper.addModuleFunc(moduleFunc) > 0) {
                result.setCode(200);
                result.setMsg("新增成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("新增失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 删除功能
    * @params idList
    * @return result || created at 2023/10/27 9:29
    */
    public Result deleteModuleFuncById(List<String> idList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (moduleFuncMapper.deleteModuleFuncById(idList) > 0 && moduleFuncMapper.deleteRoleFuncByFuncId(idList) >= 0) {
                result.setCode(200);
                result.setMsg("删除成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("删除失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 更新功能
    * @params moduleFunc
    * @return result || created at 2023/10/27 9:30
    */
    public Result updateModuleFunc(ModuleFunc moduleFunc) {
        Result result = new Result(500, "更新失败", null);
        try {
            if (moduleFuncMapper.updateModuleFuncById(moduleFunc) > 0) {
                result.setCode(200);
                result.setMsg("更新成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("更新失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 根据角色ID获取功能
    * @params roleId
    * @return result || created at 2023/10/27 9:33
    */
    public Result getModuleFuncByRoleId(String roleId) {
        Result result = new Result(500, "查询失败", null);
        try {
            List<ModuleFunc> moduleFuncList = moduleFuncMapper.getModuleFuncByRoleId(roleId);
            if (moduleFuncList != null && !moduleFuncList.isEmpty()) {
                result.setCode(200);
                result.setMsg("查询成功");
                result.setData(moduleFuncList);
            } else {
                result.setCode(200);
                result.setMsg("查询为空");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 根据条件查询功能
    * @params paramMap
    * @return result || created at 2023/10/31 10:27
    */
    public Result findByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int)paramMap.get("pageSize") * ((int)paramMap.get("pageIndex") - 1));
        try {
            List<ModuleFunc> moduleFuncList = moduleFuncMapper.findByCondition(paramMap);
            if (moduleFuncList != null && !moduleFuncList.isEmpty()) {
                paramMap.remove("pageIndex");
                paramMap.remove("pageSize");
                List<ModuleFunc> moduleFuncListNoPage = moduleFuncMapper.findByCondition(paramMap);
                int count = moduleFuncListNoPage.size();
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("count", count);
                resultMap.put("moduleFuncList", moduleFuncList);
                result.setCode(200);
                result.setMsg("查询成功");
                result.setData(resultMap);
            } else {
                result.setCode(200);
                result.setMsg("查询为空");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }
}
