package com.sunsheen.mom.generate.strategy.impl.auth;

import cn.hutool.core.util.ObjectUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ResourceAuthOperateStrategy;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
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
    private IamApi iamApi;
    @Resource
    private GlobalProperties globalProperties;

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
        IamAccountDto iamAccount = findIamAccount(globalProperties, iamApi, projectName, rootPath);

        // 添加权限
        PermissionsDto permissionsDto = buildPermissionsDto(globalProperties, iamApi, projectName, rootPath, dto);
        DasResponse<IamTypeDto> typeResp = iamApi.findTypeByCode(iamUri, globalProperties.getIam().getProjectPermissionTypeCode()).getBody();
        if (Objects.isNull(typeResp) || !typeResp.getStatus()) {
            logger.error("获取权限类型失败，原因：{}", Objects.isNull(typeResp) ? "权限系统返回为空":typeResp.getMsg());
            throw new DasException(Objects.isNull(typeResp) ? "权限系统返回为空":typeResp.getMsg());
        }
        permissionsDto.setType(typeResp.getData());
        iamApi.addPermissions(iamUri, permissionsDto);

        // 创建类型
        IamTypeDto iamTypeDto = new IamTypeDto();
        iamTypeDto.setCode(projectName);
        iamTypeDto.setName(dto.getResourceName());
        iamTypeDto.setType("1");
        iamApi.addType(iamUri, iamTypeDto);
        // 初始化按钮权限
        List<String> ids = initPageButtonAuth(iamApi, iamUri, permissionsDto);
        ids.add(permissionsDto.getId());
        // 绑定
        bindResourceAuth(iamApi, iamUri, ids, iamAccount.getRoles());
    }

    private List<String> initPageButtonAuth(IamApi iamApi, URI iamUri, PermissionsDto permissionsDto) {
        List<String> ids = new ArrayList<>();
        for (GlobalProperties.initPageBtn btn : globalProperties.getIam().getInitPageBtnList()) {
            PermissionsDto btnPermissionsDto = new PermissionsDto();
            btnPermissionsDto.setId(StrUtil.getPrimaryKey());
            btnPermissionsDto.setCode(permissionsDto.getCode() + "." + btn.getSuffix());
            btnPermissionsDto.setName(btn.getName());
            btnPermissionsDto.setParent(permissionsDto);
            btnPermissionsDto.setType(permissionsDto.getType());
            permissionsDto.setHref(btnPermissionsDto.getCode());
            iamApi.addPermissions(iamUri, btnPermissionsDto);
            ids.add(btnPermissionsDto.getId());
        }
        return ids;
    }

    @Override
    public void delete(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        ResponseEntity<DasResponse<IamTypeDto>> dasResponseResponseEntity = iamApi.findTypeByCode(iamUri, projectName);
        DasResponse dasResponse = dasResponseResponseEntity.getBody();
        if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
            iamApi.delTypeByCode(iamUri, projectName);
            log.info("权限类型[{}]删除成功!", projectName);
        }
        // 删除用户对该工程的权限
        iamApi.delPermission(iamUri, projectName, globalProperties.getIam().getProjectPermissionTypeCode());
    }

    @Override
    public void update(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        DasResponse<PermissionsDto> response = iamApi.findPermissionByCode(iamUri, projectName, globalProperties.getIam().getProjectPermissionTypeCode()).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            throw new DasException("获取权限信息失败，请检查IAM系统");
        }
        PermissionsDto permissionsDto = response.getData();
        permissionsDto.setName(dto.getResourceName());
        iamApi.updPermission(iamUri, permissionsDto);

        updateDefaultImpl(globalProperties, iamApi, dto);
    }
}
