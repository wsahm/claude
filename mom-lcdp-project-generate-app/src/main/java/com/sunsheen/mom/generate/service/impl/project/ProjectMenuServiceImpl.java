package com.sunsheen.mom.generate.service.impl.project;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenuDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenusSaveDto;
import com.sunsheen.mom.generate.pojo.vo.ProjectPublishMenuVo;
import com.sunsheen.mom.generate.service.ProjectMenuService;
import com.sunsheen.mom.generate.service.system.NavigationService;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.PermissionBatchSaveDto;
import com.sunsheen.mom.system.pojo.PermissionMenuDto;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProjectMenuServiceImpl implements ProjectMenuService {

    private final IamFeignClient iamFeignClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Resource
    private NavigationService navigationService;

    public ProjectMenuServiceImpl(IamFeignClient iamFeignClient) {
        this.iamFeignClient = iamFeignClient;
    }

    @Override
    public Restful<?> findMenu(String typeName) {
        
        List<PermissionMenuDto> permissionsDtos = iamFeignClient.findPermissionsByTypeName(typeName).getData();
        
        
        // 过滤掉 code 为三段格式的对象（如 PG.BVKL.flushed），包括子节点
        List<PermissionMenuDto> filteredPermissions = new ArrayList<>();
        if (permissionsDtos != null) {
            for (PermissionMenuDto permission : permissionsDtos) {
                // 递归过滤每个权限及其子节点
                PermissionMenuDto filteredPermission = filterPermission(permission);
                if (filteredPermission != null) {
                    filteredPermissions.add(filteredPermission);
                }
            }
        }

        // 构建菜单返回结构
        ProjectMenuDto rootMenu = new ProjectMenuDto();
        rootMenu.setId("");
        rootMenu.setChildren(buildMenuTree(filteredPermissions, null));

        return Restful.builder().data(rootMenu).build();
    }

    @Override
    public Restful<String> saveMenu(ProjectMenusSaveDto projectMenusSaveDto) {
        try {
            if (projectMenusSaveDto != null && projectMenusSaveDto.getProjectMenuDto() != null) {
                // 递归遍历菜单树，将层级结构拆解为 List<PermissionMenuDto>
                List<PermissionMenuDto> permissionMenuDtos = new ArrayList<>();
                
                ProjectMenuDto rootMenu = projectMenusSaveDto.getProjectMenuDto();
                // 如果根节点的id为空且存在子节点，则直接处理子节点作为根节点
                if ((rootMenu.getId() == null || rootMenu.getId().isEmpty()) && rootMenu.getChildren() != null) {
                    for (ProjectMenuDto child : rootMenu.getChildren()) {
                        convertToPermissionMenuDtos(child, null, permissionMenuDtos);
                    }
                } else {
                    // 按原有逻辑处理
                    convertToPermissionMenuDtos(projectMenusSaveDto.getProjectMenuDto(), null, permissionMenuDtos);
                }

                PermissionBatchSaveDto permissionBatchSaveDto = new PermissionBatchSaveDto();
                permissionBatchSaveDto.setPermissionEntities(permissionMenuDtos);
                permissionBatchSaveDto.setTypeCode(projectMenusSaveDto.getTypeName());

                // 调用 IamFeignClient 保存菜单
                iamFeignClient.savePermissionsByTypeName(permissionBatchSaveDto);
                return Restful.ok("保存成功");
            } else {
                return Restful.error("参数不全");
            }
        } catch (Exception e) {
            // 发生异常，返回失败
            return Restful.error("服务异常: " + e.getMessage());
        }
    }

    /**
     * 递归遍历菜单树，将 ProjectMenuDto 转换为 PermissionMenuDto 并添加到列表中
     * @param projectMenuDto 项目菜单 DTO
     * @param parentId 父菜单 ID
     * @param permissionMenuDtos 权限菜单 DTO 列表
     */
    private void convertToPermissionMenuDtos(ProjectMenuDto projectMenuDto, String parentId, List<PermissionMenuDto> permissionMenuDtos) {
        if (projectMenuDto == null) {
            return;
        }
        
        // 创建 PermissionMenuDto 对象
        PermissionMenuDto permissionMenuDto = new PermissionMenuDto();
        permissionMenuDto.setId(projectMenuDto.getId());
        permissionMenuDto.setCode(projectMenuDto.getPageCode());
        permissionMenuDto.setName(projectMenuDto.getText());
        permissionMenuDto.setParent(parentId);
        
        // 设置其他属性
        permissionMenuDto.setAttachmentsValue("{");
        if (projectMenuDto.getSort() != null) {
            permissionMenuDto.setAttachmentsValue(permissionMenuDto.getAttachmentsValue() + "\"sort\": " + projectMenuDto.getSort() + ",");
        }
        if (projectMenuDto.getIconCls() != null) {
            permissionMenuDto.setAttachmentsValue(permissionMenuDto.getAttachmentsValue() + "\"iconCls\": \"" + projectMenuDto.getIconCls() + "\",");
        }
        if (projectMenuDto.getType() != null) {
            permissionMenuDto.setAttachmentsValue(permissionMenuDto.getAttachmentsValue() + "\"type\": " + projectMenuDto.getType() + ",");
        }
        // 移除末尾的逗号并添加结束符
        String attachmentsValue = permissionMenuDto.getAttachmentsValue();
        if (attachmentsValue.length() > 1) {
            attachmentsValue = attachmentsValue.substring(0, attachmentsValue.length() - 1);
        }
        permissionMenuDto.setAttachmentsValue(attachmentsValue + "}");
        
        // 添加到列表
        permissionMenuDtos.add(permissionMenuDto);
        
        // 递归处理子节点
        if (projectMenuDto.getChildren() != null && !projectMenuDto.getChildren().isEmpty()) {
            for (ProjectMenuDto child : projectMenuDto.getChildren()) {
                convertToPermissionMenuDtos(child, projectMenuDto.getId(), permissionMenuDtos);
            }
        }
    }

    private List<ProjectMenuDto> buildMenuTree(List<PermissionMenuDto> permissionsDtos, PermissionMenuDto parentPermission) {
        List<ProjectMenuDto> menuList = new ArrayList<>();

        for (PermissionMenuDto permission : permissionsDtos) {
            if (parentPermission == null && permission.getParent() == null) {
                // 顶级菜单
                ProjectMenuDto menuDto = buildMenuDto(permission);
                if (permission.getChildren() != null && !permission.getChildren().isEmpty()) {
                    menuDto.setChildren(buildMenuTree(permission.getChildren(), permission));
                }
                menuList.add(menuDto);
            } else if (parentPermission != null && permission.getParent() != null && permission.getParent().equals(parentPermission.getId())) {
                // 子菜单
                ProjectMenuDto menuDto = buildMenuDto(permission);
                if (permission.getChildren() != null && !permission.getChildren().isEmpty()) {
                    menuDto.setChildren(buildMenuTree(permission.getChildren(), permission));
                }
                menuList.add(menuDto);
            }
        }

        return menuList;
    }

    /**
     * 递归过滤权限及其子节点，过滤掉 code 为三段格式的对象（如 PG.BVKL.flushed）
     * @param permission 权限对象
     * @return 过滤后的权限对象，如果需要过滤则返回 null
     */
    private PermissionMenuDto filterPermission(PermissionMenuDto permission) {
        if (permission == null) {
            return null;
        }
        
        // 检查当前权限的 code
        if (permission.getCode() != null) {
            // 检查 code 中包含的点（.）的数量，过滤掉包含两个点的对象
            String code = permission.getCode();
            int dotCount = code.length() - code.replace(".", "").length();
            if (dotCount == 2) {
                // 需要过滤，返回 null
                return null;
            }
        }
        
        // 递归过滤子节点
        if (permission.getChildren() != null && !permission.getChildren().isEmpty()) {
            List<PermissionMenuDto> filteredChildren = new ArrayList<>();
            for (PermissionMenuDto child : permission.getChildren()) {
                PermissionMenuDto filteredChild = filterPermission(child);
                if (filteredChild != null) {
                    filteredChildren.add(filteredChild);
                }
            }
            permission.setChildren(filteredChildren);
        }
        
        return permission;
    }

    private ProjectMenuDto buildMenuDto(PermissionMenuDto permission) {
        ProjectMenuDto menuDto = new ProjectMenuDto();
        menuDto.setId(permission.getId());
        menuDto.setText(permission.getName());
        menuDto.setParentName("");
        menuDto.setParentId(permission.getParent() != null ? permission.getParent() : "");
        menuDto.setPageName(permission.getName());
        menuDto.setPageCode(permission.getCode());
        menuDto.setRouteType("");

        // 解析 attachmentsValue 获取 sort, iconCls, type
        try {
            if (permission.getAttachmentsValue() != null && !permission.getAttachmentsValue().isEmpty()) {
                JsonNode attachmentsJson = objectMapper.readTree(permission.getAttachmentsValue());
                if (attachmentsJson.has("sort")) {
                    menuDto.setSort(attachmentsJson.get("sort").asInt(0));
                } else {
                    menuDto.setSort(0);
                }
                if (attachmentsJson.has("iconCls")) {
                    menuDto.setIconCls(attachmentsJson.get("iconCls").asText(""));
                } else {
                    menuDto.setIconCls("");
                }
                if (attachmentsJson.has("type")) {
                    menuDto.setType(attachmentsJson.get("type").asInt(1));
                } else {
                    menuDto.setType(1);
                }
            } else {
                menuDto.setSort(0);
                menuDto.setIconCls("");
                menuDto.setType(1);
            }
        } catch (Exception e) {
            // 解析失败，使用默认值
            menuDto.setSort(0);
            menuDto.setIconCls("");
            menuDto.setType(1);
        }

        return menuDto;
    }

    @Override
    public Restful<?> getNavigation(String projectName) {
        Restful<?> restful = navigationService.getTemporary();
        if (restful != null && restful.getData() != null) {
            Map<String, Object> dataMap = (Map<String, Object>) restful.getData();
            if (dataMap.containsKey(projectName)) {
                Object projectData = dataMap.get(projectName);
                if (projectData instanceof Map) {
                    Map<String, Object> projectMap = (Map<String, Object>) projectData;
                    if (projectMap.containsKey("children")) {
                        List<?> childrenList = (List<?>) projectMap.get("children");
                        List<ProjectPublishMenuVo> resultList = processChildren(childrenList);
                        return Restful.builder().data(resultList).build();
                    }
                }
            }
        }
        return Restful.builder().data(new ArrayList<>()).build();
    }

    /**
     * 递归处理所有层级的子节点
     */
    private List<ProjectPublishMenuVo> processChildren(List<?> childrenList) {
        List<ProjectPublishMenuVo> resultList = new ArrayList<>();
        if (childrenList == null) {
            return resultList;
        }
        
        for (Object item : childrenList) {
            // 解析为ProjectPublishMenuVo
            String jsonString = JSON.toJSONString(item);
            ProjectPublishMenuVo vo = JSON.parseObject(jsonString, ProjectPublishMenuVo.class);
            
            // 转换为Map以访问字段
            Map<String, Object> itemMap = (Map<String, Object>) item;
            
            // 设置data.url为pageCode
            if (itemMap.containsKey("pageCode")) {
                Object pageCodeObj = itemMap.get("pageCode");
                if (pageCodeObj != null) {
                    String pageCode = pageCodeObj.toString();
                    ProjectPublishMenuVo.Data data = new ProjectPublishMenuVo.Data();
                    data.setUrl(pageCode);
                    vo.setData(data);
                }
            }
            
            // 处理子节点
            List<ProjectPublishMenuVo> childVos = new ArrayList<>();
            if (itemMap.containsKey("children")) {
                Object childrenObj = itemMap.get("children");
                if (childrenObj instanceof List) {
                    List<?> children = (List<?>) childrenObj;
                    childVos = processChildren(children);
                }
            }
            vo.setChildren(childVos);
            
            // 设置leaf字段：有子节点则为false，无子节点则为true
            vo.setLeaf(childVos.isEmpty());
            
            resultList.add(vo);
        }
        
        return resultList;
    }
}
