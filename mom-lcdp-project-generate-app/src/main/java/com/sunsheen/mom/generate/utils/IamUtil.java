/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.constants.IamConstants;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
import com.sunsheen.mom.system.service.SystemUserService;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;

/**
 * @author zhengfan
 * @date 2024年10月10日
 */
public class IamUtil {

	private static final IamFeignClient iamFeignClient = SpringContextUtils.getBean(IamFeignClient.class);

	/**
	 * 删除IAM中权限
	 * 
	 * @param globalProperties
	 * @param permissionService
	 * @param projectName
	 * @param codeList
	 */
	public static void deleteIamPermission(GlobalProperties globalProperties, SystemPermissionService permissionService, String projectName,
                                           List<String> codeList) {
		URI iamUri = getIamUri(globalProperties, projectName);
		if (CollUtil.isEmpty(codeList)) {
			return;
		}
		for (String code : codeList) {
			if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				permissionService.delPermission(code, projectName);
			}
		}
	}

	public static void deleteIamPermission(GlobalProperties globalProperties, SystemPermissionService permissionService, String projectName,
			String code) {
		URI iamUri = getIamUri(globalProperties, projectName);
        permissionService.delPermission(code, projectName);
	}

	/**
	 * 增加场景对应权限
	 */
	public static void addIamPermissionGroup(GlobalProperties globalProperties, SystemPermissionService permissionService,
                                             PermissionTypeService permissionTypeService, SystemUserService systemUserService, 
                                             String projectName, String sceneCode, String sceneName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		IamTypeDto iamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(null);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(sceneCode);
		permissionsDto.setName(sceneName);
		permissionsDto.setHref(sceneCode);
        permissionService.addPermissions(permissionsDto);
		// 绑定
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			return;
		}
		Restful<IamAccountDto> responseEntity = systemUserService.findUserByToken(token, token);
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Arrays.asList(permissionId));
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
            permissionService.addRolePermission(rolePermissionDto);
		}
	}

	/**
	 * 增加场景下页面对应权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties,SystemPermissionService permissionService,
                                        PermissionTypeService permissionTypeService, SystemUserService systemUserService, 
                                        String projectName, String sceneCode) {
		String rootPath = getRootPath(globalProperties);
		String filePath = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode).toString();
		File[] files = FileUtil.ls(filePath);
		for (File file : files) {
			String fileName = file.getName();
			if (file.isDirectory() && fileName.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				addIamPermission(globalProperties, permissionService, permissionTypeService, systemUserService, projectName, sceneCode, fileName);
			}
		}
	}

	/**
	 * 增加场景单元下页面权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties, SystemPermissionService permissionService,
                                        PermissionTypeService permissionTypeService, SystemUserService systemUserService,
                                        String projectName, String sceneCode, String unitCode) {
		String rootPath = getRootPath(globalProperties);
		// 获取场景单元下所有页面并添加
		Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode, unitCode);
		File[] sceneUnitFiles = FileUtil.ls(path);
		for (File unitFile : sceneUnitFiles) {
			String unitName = unitFile.getName();
			if (!unitName.startsWith(Constants.PAGE_CODE_PREFIX_PG) || !unitFile.isFile()) {
				continue;
			}
			Path pagePath = Paths.get(unitFile.getPath());
			PageMetadata pageMetadata = FileUtil.readJsonToBean(pagePath, PageMetadata.class);
			IamUtil.addIamPermission(globalProperties, permissionService, permissionTypeService, systemUserService, 
                    projectName, sceneCode, pageMetadata.getMeta().getCode(),
					pageMetadata.getMeta().getName());
		}
	}

	/**
	 * 增加页面对应权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties, SystemPermissionService permissionService,
                                        PermissionTypeService permissionTypeService, SystemUserService systemUserService,
                                        String projectName, String sceneCode, String pageCode, String pageName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		IamTypeDto iamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		addIamPermission(globalProperties, permissionService, permissionTypeService, systemUserService, iamTypeDto, projectName, sceneCode, pageCode, pageName);
	}

	public static void addIamPermission(GlobalProperties globalProperties, 
                                        SystemPermissionService permissionService, PermissionTypeService permissionTypeService, 
                                        SystemUserService systemUserService,
                                        IamTypeDto iamTypeDto, String projectName, String sceneCode, 
                                        String pageCode, String pageName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		PermissionsDto parent = permissionService.findPermissionByCode(sceneCode, projectName).getData();
		if (iamTypeDto == null) {
			iamTypeDto = permissionTypeService.findTypeByCode(projectName).getData();
		}
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(parent);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(pageCode);
		permissionsDto.setName(pageName);
		permissionsDto.setHref(pageCode);
        permissionService.addPermissions(permissionsDto);
		// 绑定
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			return;
		}
		Restful<IamAccountDto> responseEntity = systemUserService.findUserByToken(token, token);
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Arrays.asList(permissionId));
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
            permissionService.addRolePermission(rolePermissionDto);
		}
	}

	public static URI getIamUri(GlobalProperties globalProperties, String projectName) {
		String rootPath = getRootPath(globalProperties);
        return ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
	}

	private static String getRootPath(GlobalProperties globalProperties) {
		return globalProperties.getProject().getRootPath();
	}


	/**
	 * 添加项目权限
	 * @param globalProperties
	 * @param permissionTypeService
	 * @param projectName
	 */
	public static void addProjectIamPermission(GlobalProperties globalProperties, PermissionTypeService permissionTypeService, 
                                               SystemUserService systemUserService, SystemPermissionService permissionService,
                                               String projectName, String projectAsName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		//0. 获取用户信息
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			throw new DasException("用户未登录！！！");
		}
		Restful<IamAccountDto> responseEntity = systemUserService.findUserByToken(token, token);
		if (!responseEntity.isSuccess() || Objects.isNull(responseEntity.getData())) {
			throw new DasException("用户信息获取失败");
		}
		// 1.校验权限类型是否存在
        Restful<IamTypeDto> iamTypeResponse = permissionTypeService.findTypeByCode(globalProperties.getIam().getProjectPermissionTypeCode());
		if (Objects.isNull(iamTypeResponse.getData()) || !iamTypeResponse.isSuccess()) {
			throw new DasException("配置项目权限管理的权限类型 [" + globalProperties.getIam().getProjectPermissionTypeCode() + "] 不存在");
		}

		// 2.添加权限
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setType(iamTypeResponse.getData());
		permissionsDto.setCode(projectName);
		permissionsDto.setName(projectAsName);
        permissionService.addPermissions(permissionsDto);
		// 给当前用户绑定该权限
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Collections.singletonList(permissionId));
		roleEntities = roleEntities.stream().filter(item -> !"root".equals(item.getCode())).toList();
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
            permissionService.addRolePermission(rolePermissionDto);
		}
	}

	/**
	 * 判断用户是否admin
	 */
	public static Boolean isAdmin(String account){
		List<String> roleCodes = iamFeignClient.getCodesByAccount(account).getData();
        return roleCodes != null && !roleCodes.isEmpty() && roleCodes.contains(IamConstants.ADMIN_ROLE_CODE);
	}


}
