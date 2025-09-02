package com.sunsheen.mom.generate.strategy.impl.auth;

import cn.hutool.core.util.ObjectUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ResourceAuthOperateStrategy;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 项目的权限处理策略
 *
 * @author ws
 */
@Slf4j
@Component
public class ProjectAuthOperateStrategy implements ResourceAuthOperateStrategy {
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private SystemPermissionService systemPermissionService;
    @Resource
    private PermissionTypeService permissionTypeService;
    @Resource
    private SystemUserService systemUserService;

    @Override
    public List<String> getType() {
        return List.of("project");
    }

    @Override
    public void insert(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        //0. 获取用户信息
        IamAccountDto iamAccount = findIamAccount(globalProperties, systemUserService, projectName, rootPath);

        // 添加权限
        PermissionsDto permissionsDto = buildPermissionsDto(globalProperties, systemPermissionService, permissionTypeService, projectName, rootPath, dto);
        Restful<IamTypeDto> typeResp = permissionTypeService.findTypeByCode(globalProperties.getIam().getProjectPermissionTypeCode());
        if (Objects.isNull(typeResp) || !typeResp.isSuccess()) {
            throw new DasException(typeResp.getMsg());
        }
        permissionsDto.setType(typeResp.getData());
        systemPermissionService.addPermissions(permissionsDto);

        // 创建类型
        IamTypeDto iamTypeDto = new IamTypeDto();
        iamTypeDto.setCode(projectName);
        iamTypeDto.setName(dto.getResourceName());
        iamTypeDto.setType("1");
        permissionTypeService.addType(iamTypeDto);
        // 初始化按钮权限
        List<String> ids = initPageButtonAuth(systemPermissionService, iamUri, permissionsDto);
        ids.add(permissionsDto.getId());
        // 绑定
        bindResourceAuth(systemPermissionService, iamUri, ids, iamAccount.getRoles());
    }

    private List<String> initPageButtonAuth(SystemPermissionService iamApi, URI iamUri, PermissionsDto permissionsDto) {
        List<String> ids = new ArrayList<>();
        for (GlobalProperties.initPageBtn btn : globalProperties.getIam().getInitPageBtnList()) {
            PermissionsDto btnPermissionsDto = new PermissionsDto();
            btnPermissionsDto.setId(StrUtil.getPrimaryKey());
            btnPermissionsDto.setCode(permissionsDto.getCode() + "." + btn.getSuffix());
            btnPermissionsDto.setName(btn.getName());
            btnPermissionsDto.setParent(permissionsDto);
            btnPermissionsDto.setType(permissionsDto.getType());
            permissionsDto.setHref(btnPermissionsDto.getCode());
            iamApi.addPermissions(btnPermissionsDto);
            ids.add(btnPermissionsDto.getId());
        }
        return ids;
    }

    @Override
    public void delete(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        Restful<IamTypeDto> dasResponse = permissionTypeService.findTypeByCode(projectName);
        if (dasResponse.isSuccess() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
            permissionTypeService.delTypeByCode(projectName);
            log.info("权限类型[{}]删除成功!", projectName);
        }
        // 删除用户对该工程的权限
        systemPermissionService.delPermission(projectName, globalProperties.getIam().getProjectPermissionTypeCode());
    }

    @Override
    public void update(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        Restful<PermissionsDto> response = systemPermissionService.findPermissionByCode(projectName, globalProperties.getIam().getProjectPermissionTypeCode());
        if (Objects.isNull(response) || !response.isSuccess()) {
            throw new DasException("获取权限信息失败，请检查IAM系统");
        }
        PermissionsDto permissionsDto = response.getData();
        permissionsDto.setName(dto.getResourceName());
        systemPermissionService.updPermission(permissionsDto);

        updateDefaultImpl(globalProperties, systemPermissionService, dto);
    }
}
