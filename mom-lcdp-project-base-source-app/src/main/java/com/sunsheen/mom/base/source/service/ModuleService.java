package com.sunsheen.mom.base.source.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.mom.base.source.dao.ModuleFuncMapper;
import com.sunsheen.mom.base.source.dao.ModuleMapper;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFunc;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncPurview;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFuncView;
import com.sunsheen.mom.base.source.pojo.entity.Module;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.annotation.Resource;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.sunsheen.mom.base.source.utils.Result;

import java.util.*;

@Service
public class ModuleService {
    @Resource
    private ModuleMapper moduleMapper;
    @Resource
    private ModuleFuncMapper moduleFuncMapper;

    /**
     * @return result || created at 2023/10/26 17:53
     * @author WZY
     * @describe 获取所有模块和功能
     * @params
     */
    public Result getModuleFuncAll() {
        Result result = new Result(500, "查询失败", null);
        try {
            String token = TokenUtil.getRequest().getHeader("token");
            List<ModuleFuncView> moduleFuncListTree = new ArrayList<>();
            if (JWT.decode(token).getAudience() == null) {
                // 创建一个HttpClient实例
                HttpClient httpClient = HttpClients.createDefault();
                // 创建一个HttpGet请求对象
                HttpGet request = new HttpGet("http://iam.das.sunsheen.cn/das-iam/type/get-iamtype-permissiongroups");
                // 发送请求并接收响应
                HttpResponse response = httpClient.execute(request);
                // 获取响应实体
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    // 处理响应
                    int statusCode = response.getStatusLine().getStatusCode();
                    String responseBody = EntityUtils.toString(entity);
                    if (statusCode == 200) {
                        List<Map<String, Object>> responseList = (List<Map<String, Object>>) JSONObject.parseObject(responseBody, List.class);
                        List<Map<String, Object>> moduleList;
                        for (Map<String, Object> responseMap : responseList) {
                            String code = (String) responseMap.get("code");
                            if (code.equals("base-data-config")) {
                                moduleList = (List<Map<String, Object>>) responseMap.get("permissionGroupList");
                                for (Map<String, Object> moduleMap : moduleList) {
                                    ModuleFuncView moduleFuncView = new ModuleFuncView();
                                    moduleFuncView.setId((String) moduleMap.get("id"));
                                    moduleFuncView.setPid(("").equals((String) moduleMap.get("belongto")) ? null : (String) moduleMap.get("belongto"));
                                    moduleFuncView.setName((String) moduleMap.get("name"));
                                    moduleFuncView.setCode((String) moduleMap.get("code"));
                                    if (moduleMap.get("ext") != null && !"".equals((String) moduleMap.get("ext"))) {
                                        if (((String) moduleMap.get("ext")).contains(";")) {
                                            if (((String) moduleMap.get("ext")).split(";").length == 2) {
                                                String[] exts = ((String) moduleMap.get("ext")).split(";");
                                                moduleFuncView.setAddr(exts[0]);
                                                moduleFuncView.setModImg(exts[1]);
                                            }
                                        } else if (((String) moduleMap.get("ext")).charAt(0) == '/') {
                                            moduleFuncView.setAddr((String) moduleMap.get("ext"));
                                        } else {
                                            moduleFuncView.setModImg((String) moduleMap.get("ext"));
                                        }
                                    }
                                    moduleFuncView.setIsModule("Y");
                                    moduleFuncListTree.add(moduleFuncView);
                                }
                                break;
                            }
                        }
                    }
                }
            } else {
                List<Module> moduleList = moduleMapper.getModuleAll();
                List<ModuleFunc> moduleFuncList = moduleFuncMapper.getModuleFuncAll();
                List<String> idList = new ArrayList<>();
                for (Module module : moduleList) {
                    idList.add(module.getId());
                }
                for (ModuleFunc moduleFunc : moduleFuncList) {
                    idList.add(moduleFunc.getId());
                }
                for (String id : idList) {
                    moduleFuncListTree.addAll(moduleMapper.selectModuleFuncTree(id));
                    moduleFuncListTree = new ArrayList<>(new LinkedHashSet<>(moduleFuncListTree));
                }
            }
            // config可以配置属性字段名和排序等等
            TreeNodeConfig config = new TreeNodeConfig();
            config.setIdKey("id");
            config.setParentIdKey("pid");
            config.setWeightKey("name");
            config.setNameKey("name");
            List<Tree<Object>> treeNodes = TreeUtil.build(moduleFuncListTree, null, config, (object, tree) -> {
                // 扩展属性 ...
                tree.putAll(BeanUtil.beanToMap(object));
            });
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/30 10:17
     * @author WZY
     * @describe 判断模块编码是否已存在
     * @params modCode
     */
    public Result isModCodeExist(String modCode) {
        Result result = new Result(500, "查询失败", null);
        try {
            if (moduleMapper.findByModCode(modCode) != null) {
                result.setCode(200);
                result.setMsg("模块编码已被使用");
                result.setData(true);
            } else {
                result.setCode(200);
                result.setMsg("模块编码尚未使用");
                result.setData(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/26 17:54
     * @author WZY
     * @describe 新增模块
     * @params module
     */
    public Result addModule(Module module) {
        Result result = new Result(500, "新增失败", null);
        String modCode = module.getModCode();
        if (moduleMapper.findByModCode(modCode) != null) {
            result.setCode(200);
            result.setMsg("模块编码已被使用");
            return result;
        }
        try {
            module.setId(IdUtil.getSnowflakeNextIdStr());
            if (moduleMapper.addModule(module) > 0) {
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
     * @return result || created at 2023/10/30 10:29
     * @author WZY
     * @describe 上传模块图片
     * @params id, modImg
     */
    public Result uploadModImg(String id, MultipartFile modImg) {
        Result result = new Result(500, "上传失败", null);
        try {
            // 将上传的图片文件转换为字节数组
            byte[] imageBytes = modImg.getBytes();
            // 将字节数组进行 Base64 编码
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            if (moduleMapper.updateModImg(id, base64Image) > 0) {
                result.setCode(200);
                result.setMsg("上传成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("上传失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/26 17:56
     * @author WZY
     * @describe 删除模块
     * @params idList
     */
    public Result deleteModuleById(List<String> idList) {
        Result result = new Result(500, "删除失败", null);
        try {
            if (moduleMapper.deleteModuleById(idList) > 0 && moduleFuncMapper.deleteModuleFuncByModId(idList) >= 0
                    && moduleFuncMapper.deleteRoleModuleByModId(idList) >= 0 && moduleFuncMapper.deleteRoleFuncByModId(idList) >= 0) {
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
     * @return result || created at 2023/10/26 17:57
     * @author WZY
     * @describe 更新模块
     * @params module
     */
    public Result updateModule(Module module) {
        Result result = new Result(500, "更新失败", null);
        try {
            if (moduleMapper.updateModuleById(module) > 0) {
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
     * @return result || created at 2023/10/26 17:57
     * @author WZY
     * @describe 根据角色ID获取模块和功能
     * @params roleId
     */
    public Result getModuleFuncByRoleId(String roleId) {
        Result result = new Result(500, "查询失败", null);
        try {
            String token = TokenUtil.getRequest().getHeader("token");
            List<ModuleFuncPurview> moduleFuncPurviewListTree = new ArrayList<>();
            if (JWT.decode(token).getAudience() == null) {
                // 创建一个HttpClient实例
                HttpClient httpClient = HttpClients.createDefault();
                // 创建一个HttpGet请求对象
                HttpGet request = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/role-permissions" + "?roleId=" + roleId);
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
                        List<Map<String, Object>> mapList = (List<Map<String, Object>>) jsonObject.get("permissionGroup");
                        for (Map<String, Object> map : mapList) {
                            ModuleFuncPurview moduleFuncPurview = new ModuleFuncPurview();
                            moduleFuncPurview.setId((String) map.get("id"));
                            moduleFuncPurview.setPid(("").equals((String) map.get("belongto")) ? null : (String) map.get("belongto"));
                            moduleFuncPurview.setName((String) map.get("name"));
                            if (map.get("ext") != null && !"".equals((String) map.get("ext"))) {
                                if (((String) map.get("ext")).contains(";")) {
                                    if (((String) map.get("ext")).split(";").length == 2) {
                                        String[] exts = ((String) map.get("ext")).split(";");
                                        moduleFuncPurview.setAddr(exts[0]);
                                    }
                                } else if (((String) map.get("ext")).charAt(0) == '/') {
                                    moduleFuncPurview.setAddr((String) map.get("ext"));
                                }
                            }
                            moduleFuncPurview.setRoleId(roleId);
                            moduleFuncPurview.setModId((String) map.get("id"));
                            moduleFuncPurview.setIsModule("Y");
                            moduleFuncPurview.setAllSelected("Y");
                            moduleFuncPurviewListTree.add(moduleFuncPurview);
                        }
                    }
                }
            } else {
                List<ModuleFuncPurview> moduleFuncPurviewList = moduleMapper.getModuleFuncPurviewByRoleId(roleId);
                List<String> idList = new ArrayList<>();
                for (ModuleFuncPurview moduleFuncPurview : moduleFuncPurviewList) {
                    idList.add(moduleFuncPurview.getId());
                }
                for (String id : idList) {
                    moduleFuncPurviewListTree.addAll(moduleMapper.selectModuleFuncPurviewTree(id));
                    moduleFuncPurviewListTree = new ArrayList<>(new LinkedHashSet<>(moduleFuncPurviewListTree));
                }
            }
            // config可以配置属性字段名和排序等等
            TreeNodeConfig config = new TreeNodeConfig();
            config.setIdKey("id");
            config.setParentIdKey("pid");
            config.setWeightKey("name");
            config.setNameKey("name");
            List<Tree<Object>> treeNodes = TreeUtil.build(moduleFuncPurviewListTree, null, config, (object, tree) -> {
                // 扩展属性 ...
                tree.putAll(BeanUtil.beanToMap(object));
            });
            result.setCode(200);
            result.setMsg("查询成功");
            result.setData(treeNodes);
        } catch (Exception e) {
            e.printStackTrace();
            result.setMsg("查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * @return result || created at 2023/10/31 10:24
     * @author WZY
     * @describe 根据条件查询模块和功能
     * @params paramMap
     */
    public Result findByCondition(Map<String, Object> paramMap) {
        Result result = new Result(500, "查询失败", null);
        paramMap.put("pageIndex", paramMap.get("pageIndex") == null ? null : (int) paramMap.get("pageSize") * ((int) paramMap.get("pageIndex") - 1));
        try {
            List<ModuleFuncView> moduleFuncList = moduleMapper.findByCondition(paramMap);
            if (moduleFuncList != null && !moduleFuncList.isEmpty()) {
                List<ModuleFuncView> moduleFuncListTree = new ArrayList<>();
                for (ModuleFuncView moduleFunc : moduleFuncList) {
                    moduleFuncListTree.addAll(moduleMapper.selectModuleFuncTree(moduleFunc.getId()));
                    moduleFuncListTree = new ArrayList<>(new LinkedHashSet<>(moduleFuncListTree));
                }
                // config可以配置属性字段名和排序等等
                TreeNodeConfig config = new TreeNodeConfig();
                config.setIdKey("id");
                config.setParentIdKey("pid");
                config.setWeightKey("name");
                config.setNameKey("name");
                List<Tree<Object>> treeNodes = TreeUtil.build(moduleFuncListTree, null, config, (object, tree) -> {
                    // 扩展属性 ...
                    tree.putAll(BeanUtil.beanToMap(object));
                });
                paramMap.remove("pageIndex");
                paramMap.remove("pageSize");
                List<ModuleFuncView> moduleFuncListNoPage = moduleMapper.findByCondition(paramMap);
                int count = moduleFuncListNoPage.size();
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("count", count);
                resultMap.put("treeNodes", treeNodes);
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
