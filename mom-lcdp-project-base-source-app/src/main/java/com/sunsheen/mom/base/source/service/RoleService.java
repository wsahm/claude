package com.sunsheen.mom.base.source.service;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.mom.base.source.dao.RoleMapper;
import com.sunsheen.mom.base.source.pojo.entity.Role;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;


@Service
public class RoleService {
    @Resource
    private RoleMapper roleMapper;
    /**
    *
    * @author LQ
    * @Describe 根据用户获取用户角色列表
    * @params [account]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.Role> || created at 2023/8/7 9:22
    *
    */
    public List<Role> getRoleListByUser(String account) throws IOException {
        try {
            String token = TokenUtil.getRequest().getHeader("token");
            if (JWT.decode(token).getAudience() == null) {
                try {
                    List<Role> roleList = new ArrayList<>();
                    // 创建一个HttpClient实例
                    HttpClient httpClient1 = HttpClients.createDefault();
                    // 创建一个HttpGet请求对象
                    HttpGet request1 = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/user" + "?account=" + account);
                    // 发送请求并接收响应
                    HttpResponse response1 = httpClient1.execute(request1);
                    // 获取响应实体
                    HttpEntity entity1 = response1.getEntity();
                    if (entity1 != null) {
                        // 处理响应
                        int statusCode1 = response1.getStatusLine().getStatusCode();
                        String responseBody1 = EntityUtils.toString(entity1);
                        if (statusCode1 == 200) {
                            JSONObject jsonObject1 = JSONObject.parseObject(responseBody1);
                            String userId = jsonObject1.getString("id");
                            // 创建一个HttpClient实例
                            HttpClient httpClient = HttpClients.createDefault();
                            // 创建一个HttpGet请求对象
                            HttpGet request = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/users-roles" + "?userId=" + userId);
                            // 发送请求并接收响应
                            HttpResponse response = httpClient.execute(request);
                            // 获取响应实体
                            HttpEntity entity = response.getEntity();
                            if (entity != null) {
                                // 处理响应
                                int statusCode = response.getStatusLine().getStatusCode();
                                String responseBody = EntityUtils.toString(entity);
                                if (statusCode == 200) {
                                    List<Map<String, Object>> jsonObject = (List<Map<String, Object>>) JSONObject.parseObject(responseBody, List.class);
                                    boolean flag = false;
                                    for (Map<String, Object> map : jsonObject) {
                                        Role role;
                                        if (map.get("id").equals("1") && map.get("code").equals("admin")) {
                                            role = roleMapper.findByCode("sysadmin");
                                            roleList.add(role);
                                        } else if (!flag) {
                                            role = roleMapper.findByCode("developer");
                                            roleList.add(role);
                                            flag = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return roleList;
                } catch (Exception e) {
                    e.printStackTrace();
                    throw e;
                }
            }
            return roleMapper.getRolesByUser(account);
        }catch (Exception e){
            e.printStackTrace();
            throw e;
        }
    }

    /**
    * @author WZY
    * @describe 获取所有角色
    * @params
    * @return result || created at 2023/10/26 17:41
    */
    public Result getRoleAll() {
        Result result = new Result(500, "查询失败", null);
        String token = TokenUtil.getRequest().getHeader("token");
        if (JWT.decode(token).getAudience() == null) {
            try {
                // 创建一个HttpClient实例
                HttpClient httpClient = HttpClients.createDefault();
                // 创建一个HttpGet请求对象
                HttpGet request = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/roles" + "?frame=react");
                // 发送请求并接收响应
                HttpResponse response = httpClient.execute(request);
                // 获取响应实体
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    // 处理响应
                    int statusCode = response.getStatusLine().getStatusCode();
                    String responseBody = EntityUtils.toString(entity);
                    if (statusCode == 200) {
                        JSONObject jsonObject = JSONObject.parseObject(responseBody);
                        List<Map<String, Object>> mapList = (List<Map<String, Object>>) jsonObject.get("data");
                        List<Role> roleList = new ArrayList<>();
                        for (Map<String, Object> map : mapList) {
                            Role role = new Role();
                            role.setId((String) map.get("id"));
                            role.setCode((String) map.get("code"));
                            role.setText((String) map.get("name"));
                            roleList.add(role);
                        }
                        result.setCode(200);
                        result.setMsg("查询成功");
                        result.setData(roleList);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.setMsg("查询失败：" + e.getMessage());
            }
            return result;
        }
        try {
            List<Role> roleList = roleMapper.getRoleAll();
            if (roleList != null && !roleList.isEmpty()) {
                result.setCode(200);
                result.setMsg("查询成功");
                result.setData(roleList);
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
    * @describe 判断角色编码是否已存在
    * @params code
    * @return result || created at 2023/10/30 10:09
    */
    public Result isCodeExist(String code) {
        Result result = new Result(500, "查询失败", null);
        try {
            if (roleMapper.findByCode(code) != null) {
                result.setCode(200);
                result.setMsg("角色编码已被使用");
                result.setData(true);
            } else {
                result.setCode(200);
                result.setMsg("角色编码尚未使用");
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
    * @describe 新增角色
    * @params role
    * @return result || created at 2023/10/26 17:44
    */
    public Result addRole(Role role) {
        Result result = new Result(500, "新增失败", null);
        String code = role.getCode();
        if (roleMapper.findByCode(code) != null) {
            result.setCode(200);
            result.setMsg("角色编码已被使用");
            return result;
        }
        try {
            role.setId(IdUtil.getSnowflakeNextIdStr());
            if (roleMapper.addRole(role) > 0) {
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
    * @describe 删除角色
    * @params idList
    * @return result || created at 2023/10/26 17:45
    */
    public Result deleteRoleById(List<String> idList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (roleMapper.deleteRoleById(idList) > 0 && roleMapper.deleteRoleModuleByRoleId(idList) >= 0 &&
                    roleMapper.deleteRoleFuncByRoleId(idList) >= 0 && roleMapper.deleteUserRoleByRoleId(idList) >= 0) {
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
    * @describe 更新角色
    * @params role
    * @return result || created at 2023/10/26 17:46
    */
    public Result updateRole(Role role) {
        Result result = new Result(500, "更新失败", null);
        try {
            if (roleMapper.updateRoleById(role) > 0) {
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
    * @describe 给角色添加模块
    * @params paramList
    * @return result || created at 2023/10/26 17:47
    */
    public Result addRoleModule(List<Map<String, String>> paramList) {
        Result result = new Result(500, "添加失败", null);
        try {
            for (Map<String, String> paramMap : paramList) {
                paramMap.put("id", IdUtil.getSnowflakeNextIdStr());
            }
            if (roleMapper.addRoleModule(paramList) > 0) {
                result.setCode(200);
                result.setMsg("添加成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("添加失败：" + e.getMessage());
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 给角色删除模块
    * @params paramList
    * @return result || created at 2023/10/26 17:48
    */
    public Result deleteRoleModule(List<Map<String, Object>> paramList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (roleMapper.deleteRoleModule(paramList) > 0 && roleMapper.deleteRoleModuleFunc(paramList) >= 0) {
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
    * @describe 清空角色功能和模块
    * @params roleId
    * @return result || created at 2023/11/8 15:44
    */
    public Result deleteRoleFuncModAll(String roleId) {
        Result result = new Result(500, "删除失败", null);
        int funcCount = roleMapper.findRoleFuncByRoleId(roleId);
        int moduleCount = roleMapper.findRoleModuleByRoleId(roleId);
        if (funcCount == 0 && moduleCount == 0) {
            result.setCode(200);
            result.setMsg("该角色还没有关联任何模块与功能");
            return result;
        }
        List<String> roleIdList = new ArrayList<>();
        roleIdList.add(roleId);
        if (roleMapper.deleteRoleFuncByRoleId(roleIdList) > 0 && roleMapper.deleteRoleModuleByRoleId(roleIdList) > 0) {
            int funcCount2 = roleMapper.findRoleFuncByRoleId(roleId);
            int moduleCount2 = roleMapper.findRoleModuleByRoleId(roleId);
            if (funcCount2 == 0 && moduleCount2 == 0) {
                result.setCode(200);
                result.setMsg("删除成功");
            }
        }
        return result;
    }

    /**
    * @author WZY
    * @describe 给角色添加功能和模块
    * @params paramList
    * @return result || created at 2023/10/26 17:48
    */
    public Result addRoleFunc(List<Map<String, String>> paramList) {
        Result result = new Result(500, "添加失败", null);
        if (paramList == null || paramList.isEmpty()) {
            result.setMsg("参数不能为空");
            return result;
        }

        try {
            // 先删除该角色所有功能和模块
            List<String> roleIdList = new ArrayList<>();
            roleIdList.add(paramList.get(0).get("roleId"));
            roleMapper.deleteRoleFuncByRoleId(roleIdList);
            roleMapper.deleteRoleModuleByRoleId(roleIdList);

            // 给角色添加功能
            for (Map<String, String> paramMap : paramList) {
                paramMap.put("id", IdUtil.getSnowflakeNextIdStr());
            }
            if (roleMapper.addRoleFunc(paramList) > 0) {
                // 1.功能所属的模块（原参数中已有的模块）
                List<Map<String, String>> paramList2 = new ArrayList<>();
                Set<String> modIdSet = new HashSet<>();
                for (Map<String, String> paramMap : paramList) {
                    String modId = paramMap.get("modId");
                    if (!modIdSet.contains(modId)) {
                        modIdSet.add(modId);
                        Map<String, String> newParamMap = new HashMap<>(paramMap);
                        newParamMap.put("id", IdUtil.getSnowflakeNextIdStr());
                        newParamMap.remove("funcId");
                        paramList2.add(newParamMap);
                    }
                }
                // 2.功能所属的模块的父模块，依次向上循环递增，直到最上层为止（原参数中没有的模块）
                List<Map<String, String>> paramList3 = new ArrayList<>();
                Set<String> visitedModIds = new HashSet<>();
                for (Map<String, String> paramMap : paramList2) {
                    String modId = paramMap.get("modId");
                    String roleId = paramMap.get("roleId");
                    String currentModId = modId;
                    String parentModId = roleMapper.getModPidByModId(currentModId);
                    while (parentModId != null) {
                        Map<String, String> paramMap1 = new HashMap<>();
                        // 不添加modId重复的元素
                        if (!visitedModIds.contains(parentModId) && !isModIdExists(paramList2, parentModId)) {
                            paramMap1.put("id", IdUtil.getSnowflakeNextIdStr());
                            paramMap1.put("modId", parentModId);
                            paramMap1.put("roleId", roleId);
                            paramList3.add(paramMap1);
                            visitedModIds.add(parentModId);
                        }
                        currentModId = parentModId;
                        parentModId = roleMapper.getModPidByModId(currentModId);
                    }
                }

                // 3.要添加的所有模块（1、2合并）
                List<Map<String, String>> paramList4 = new ArrayList<>();
                paramList4.addAll(paramList2);
                paramList4.addAll(paramList3);

                // 循环遍历要添加的所有模块，判断每个模块是否全选
                // 已选的所有功能
                Set<String> selectedFunctions = new HashSet<>();
                for (Map<String, String> paramMap1: paramList) {
                    String funcId = paramMap1.get("funcId");
                    selectedFunctions.add(funcId);
                }
                for (Map<String, String> paramMap : paramList4) {
                    // 该模块的所有功能
                    Set<String> allFunctions = getAllFunctionsForModule(paramMap.get("modId"));
                    // 判断该模块的所有功能是否都能在已选的所有功能中找到
                    boolean flag = true;
                    for (String funcId : allFunctions) {
                        if (!selectedFunctions.contains(funcId)) {
                            flag = false;
                            break;
                        }
                    }
                    if (flag) {
                        paramMap.put("allSelected", "Y");
                    } else {
                        paramMap.put("allSelected", "N");
                    }
                }
                if (roleMapper.addRoleModule(paramList4) > 0) {
                    result.setCode(200);
                    result.setMsg("添加成功");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("添加失败：" + e.getMessage());
        }
        return result;
    }

    public static boolean isModIdExists(List<Map<String, String>> mapList, String modId) {
        for (Map<String, String> map : mapList) {
            if (map.containsKey("modId") && map.get("modId").equals(modId)) {
                return true;
            }
        }
        return false;
    }

    // 获取一个模块下的所有功能，包括子模块的功能
    private Set<String> getAllFunctionsForModule(String modId) {
        Set<String> allFunctions = new HashSet<>();
        // 查询指定模块及其子模块的功能
        List<String> childModules = roleMapper.findSubModIdByModId(modId);
        for (String childModId : childModules) {
            List<String> childFunctions = roleMapper.findModuleFuncIdByCondition(childModId);
            allFunctions.addAll(childFunctions);
        }
        return allFunctions;
    }

    /**
    * @author WZY
    * @describe 给角色删除功能
    * @params paramList
    * @return result || created at 2023/10/26 17:49
    */
    public Result deleteRoleFunc(List<Map<String, Object>> paramList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (roleMapper.deleteRoleFunc(paramList) > 0) {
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
    * @describe 根据条件查询角色
    * @params paramMap
    * @return result || created at 2023/10/31 10:23
    */
    public Result findByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int)paramMap.get("pageSize") * ((int)paramMap.get("pageIndex") - 1));
        try {
            List<Role> roleList = roleMapper.findByCondition(paramMap);
            if (roleList != null && !roleList.isEmpty()) {
                paramMap.remove("pageIndex");
                paramMap.remove("pageSize");
                List<Role> roleListNoPage = roleMapper.findByCondition(paramMap);
                int count = roleListNoPage.size();
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("count", count);
                resultMap.put("roleList", roleList);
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
