package com.sunsheen.mom.generate.strategy.impl.auth;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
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
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 工厂的权限处理策略
 *
 * @author ws
 */
@Slf4j
@Component
public class SpecializedAuthOperateStrategy implements ResourceAuthOperateStrategy {
    @Resource
    private IamApi iamApi;
    @Resource
    private GlobalProperties globalProperties;

    @Override
    public List<String> getType() {
        return List.of(Constants.PROFESSIONAL_CODE_PREFIX_PRO, Constants.SCENE_CODE_PREFIX_CJ);
    }

    @Override
    public void insert(ResourceOperateDto dto) {
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = dto.getProjectName();

        URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
        IamAccountDto iamAccount = findIamAccount(globalProperties, iamApi, projectName, rootPath);

        // 添加权限
        PermissionsDto permissionsDto = buildPermissionsDto(globalProperties, iamApi, projectName, rootPath, dto);
        permissionsDto.setParent(null);
        iamApi.addPermissions(iamUri, permissionsDto);

        // 绑定
        bindResourceAuth(iamApi, iamUri, Collections.singletonList(permissionsDto.getId()), iamAccount.getRoles());
    }

    @Override
    public void delete(ResourceOperateDto dto) {
        deleteDefaultImpl(globalProperties, iamApi, dto);
    }

    @Override
    public void update(ResourceOperateDto dto) {
        updateDefaultImpl(globalProperties, iamApi, dto);
    }
}
