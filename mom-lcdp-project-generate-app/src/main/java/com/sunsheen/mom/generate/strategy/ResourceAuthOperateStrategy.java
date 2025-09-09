package com.sunsheen.mom.generate.strategy;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.utils.IamUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.List;
import java.util.Objects;

/**
 * 资源权限操作策略
 *
 * @author ws
 */
public interface ResourceAuthOperateStrategy {
    Logger logger = LoggerFactory.getLogger(ResourceAuthOperateStrategy.class);

    /**
     * 获取能处理的资源类型
     */
    List<String> getType();

    /**
     * 新增权限
     *
     * @param dto
     */
    void insert(ResourceOperateDto dto);

    /**
     * 删除权限
     *
     * @param dto
     */
    void delete(ResourceOperateDto dto);

    /**
     * 修改权限
     *
     * @param dto
     */
    void update(ResourceOperateDto dto);

    /**
     * 绑定权限
     *
     * @param iamApi
     * @param iamUri
     * @param permissionIds
     */
    default void bindResourceAuth(SystemPermissionService iamApi, URI iamUri, List<String> permissionIds, List<IamAccountDto.RoleEntity> roleEntities) {
        RolePermissionDto rolePermissionDto = new RolePermissionDto();
        rolePermissionDto.setPermissionGroupId(permissionIds);
        roleEntities = roleEntities.stream().filter(item -> !"root".equals(item.getCode())).toList();
        for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
            String roleId = roleEntity.getId();
            rolePermissionDto.setRoleId(roleId);
            iamApi.addRolePermission(rolePermissionDto);
        }
    }

    /**
     * 删除权限默认实现
     *
     * @param globalProperties
     * @param permissionService
     * @param dto
     */
    default void deleteDefaultImpl(GlobalProperties globalProperties, SystemPermissionService permissionService, ResourceOperateDto dto) {
        IamUtil.deleteIamPermission(globalProperties, permissionService, dto.getProjectName(), dto.getResourceCode());
    }

    default void updateDefaultImpl(GlobalProperties globalProperties, SystemPermissionService iamApi, ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();
        String code = dto.getResourceCode();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        Restful<PermissionsDto> response = iamApi.findPermissionByCode(code, projectName);
        if (Objects.isNull(response) || !response.isSuccess()) {
            throw new DasException(response.getMsg());
        }
        if (Objects.isNull(response.getData())) {
            logger.warn("权限[{}]不存在，将会新建一个", code);
            insert(dto);
            return;
        }
        PermissionsDto permissionsDto = response.getData();
        permissionsDto.setName(dto.getResourceName());
        iamApi.updPermission(permissionsDto);
    }

    /**
     * 获取用户信息
     * @param globalProperties
     * @param iamApi
     * @param projectName
     * @param rootPath
     * @return
     */
    default IamAccountDto findIamAccount(GlobalProperties globalProperties, SystemUserService iamApi, String projectName, String rootPath) {
        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        String token = TokenUtil.getToken();
        String refreshToken = TokenUtil.getRefreshToken();
        if (StrUtil.isEmpty(token)) {
            throw new DasException("用户未登录！！！");
        }
        Restful<IamAccountDto> userResp = iamApi.findUserByToken(token, refreshToken);
        if (Objects.isNull(userResp.getData())) {
            throw new DasException("用户信息获取失败");
        }
        return userResp.getData();
    }

    /**
     * 构建权限信息
     * @param globalProperties
     * @param iamApi
     * @param projectName
     * @param rootPath
     * @param dto
     * @return
     */
    default PermissionsDto buildPermissionsDto(GlobalProperties globalProperties, SystemPermissionService iamApi,
                                               PermissionTypeService permissionTypeService,
                                               String projectName, String rootPath, ResourceOperateDto dto) {
        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        PermissionsDto parent = null;
        if (StrUtil.isNotBlank(dto.getParentCode())) {
            Restful<PermissionsDto> response = iamApi.findPermissionByCode(dto.getParentCode(), projectName);
            if (Objects.isNull(response) || !response.isSuccess()) {
                throw new DasException(response.getMsg());
            }
            parent = response.getData();
        }
        // 删除编码为code的权限
        delete(dto);
        // 获取类型
        Restful<IamTypeDto> typeResp = permissionTypeService.findTypeByCode(projectName);
        if (Objects.isNull(typeResp) || !typeResp.isSuccess()) {
            throw new DasException(typeResp.getMsg());
        }
        IamTypeDto iamTypeDto = typeResp.getData();
        String permissionId = StrUtil.getPrimaryKey();
        // 构建创建权限参数
        PermissionsDto permissionsDto = new PermissionsDto();
        permissionsDto.setId(permissionId);
        permissionsDto.setParent(parent);
        permissionsDto.setType(iamTypeDto);
        permissionsDto.setCode(dto.getResourceCode());
        permissionsDto.setName(dto.getResourceName());
        permissionsDto.setHref(dto.getResourceCode());
        return permissionsDto;
    }
}
