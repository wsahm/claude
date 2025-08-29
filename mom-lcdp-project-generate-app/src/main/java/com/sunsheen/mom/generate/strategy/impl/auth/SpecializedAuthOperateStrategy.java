package com.sunsheen.mom.generate.strategy.impl.auth;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ResourceAuthOperateStrategy;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Collections;
import java.util.List;

/**
 * 工厂的权限处理策略
 *
 * @author ws
 */
@Slf4j
@Component
public class SpecializedAuthOperateStrategy implements ResourceAuthOperateStrategy {
    @Resource
    private GlobalProperties globalProperties;
    @Resource
    private SystemPermissionService systemPermissionService;
    @Resource
    private SystemUserService systemUserService;
    @Resource
    private PermissionTypeService permissionTypeService;

    @Override
    public List<String> getType() {
        return List.of(Constants.PROFESSIONAL_CODE_PREFIX_PRO, Constants.SCENE_CODE_PREFIX_CJ);
    }

    @Override
    public void insert(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        IamAccountDto iamAccount = findIamAccount(globalProperties, systemUserService, projectName, rootPath);

        // 添加权限
        PermissionsDto permissionsDto = buildPermissionsDto(globalProperties, systemPermissionService, permissionTypeService, projectName, rootPath, dto);
        permissionsDto.setParent(null);
        systemPermissionService.addPermissions(permissionsDto);

        // 绑定
        bindResourceAuth(systemPermissionService, iamUri, Collections.singletonList(permissionsDto.getId()), iamAccount.getRoles());
    }

    @Override
    public void delete(ResourceOperateDto dto) {
        deleteDefaultImpl(globalProperties, systemPermissionService, dto);
    }

    @Override
    public void update(ResourceOperateDto dto) {
        updateDefaultImpl(globalProperties, systemPermissionService, dto);
    }
}
