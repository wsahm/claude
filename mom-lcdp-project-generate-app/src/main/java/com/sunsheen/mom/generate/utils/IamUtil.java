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

import com.sunsheen.mom.common.exception.DasException;
import org.springframework.http.ResponseEntity;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.iam.RolePermissionDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.collection.CollUtil;

/**
 * @author zhengfan
 * @date 2024年10月10日
 */
public class IamUtil {

	/**
	 * 删除IAM中权限
	 * 
	 * @param globalProperties
	 * @param iamApi
	 * @param projectName
	 * @param codeList
	 */
	public static void deleteIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			List<String> codeList) {
		URI iamUri = getIamUri(globalProperties, projectName);
		if (CollUtil.isEmpty(codeList)) {
			return;
		}
		for (String code : codeList) {
			if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				iamApi.delPermission(iamUri, code, projectName);
			}
		}
	}

	public static void deleteIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String code) {
		URI iamUri = getIamUri(globalProperties, projectName);
		iamApi.delPermission(iamUri, code, projectName);
	}

	/**
	 * 增加场景对应权限
	 */
	public static void addIamPermissionGroup(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode, String sceneName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		IamTypeDto iamTypeDto = iamApi.findTypeByCode(iamUri, projectName).getBody().getData();
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(null);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(sceneCode);
		permissionsDto.setName(sceneName);
		permissionsDto.setHref(sceneCode);
		iamApi.addPermissions(iamUri, permissionsDto);
		// 绑定
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			return;
		}
		ResponseEntity<DasResponse<IamAccountDto>> responseEntity = iamApi.findUserByToken(iamUri, token, token);
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getBody().getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Arrays.asList(permissionId));
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
			iamApi.addRolePermission(iamUri, rolePermissionDto);
		}
	}

	/**
	 * 增加场景下页面对应权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode) {
		String rootPath = getRootPath(globalProperties);
		String filePath = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode).toString();
		File[] files = FileUtil.ls(filePath);
		for (File file : files) {
			String fileName = file.getName();
			if (file.isDirectory() && fileName.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
				addIamPermission(globalProperties, iamApi, projectName, sceneCode, fileName);
			}
		}
	}

	/**
	 * 增加场景单元下页面权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode, String unitCode) {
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
			IamUtil.addIamPermission(globalProperties, iamApi, projectName, sceneCode, pageMetadata.getMeta().getCode(),
					pageMetadata.getMeta().getName());
		}
	}

	/**
	 * 增加页面对应权限
	 */
	public static void addIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode, String pageCode, String pageName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		IamTypeDto iamTypeDto = iamApi.findTypeByCode(iamUri, projectName).getBody().getData();
		addIamPermission(globalProperties, iamApi, iamTypeDto, projectName, sceneCode, pageCode, pageName);
	}

	public static void addIamPermission(GlobalProperties globalProperties, IamApi iamApi, IamTypeDto iamTypeDto,
			String projectName, String sceneCode, String pageCode, String pageName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		PermissionsDto parent = iamApi.findPermissionByCode(iamUri, sceneCode, projectName).getBody().getData();
		if (iamTypeDto == null) {
			iamTypeDto = iamApi.findTypeByCode(iamUri, projectName).getBody().getData();
		}
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setParent(parent);
		permissionsDto.setType(iamTypeDto);
		permissionsDto.setCode(pageCode);
		permissionsDto.setName(pageName);
		permissionsDto.setHref(pageCode);
		iamApi.addPermissions(iamUri, permissionsDto);
		// 绑定
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			return;
		}
		ResponseEntity<DasResponse<IamAccountDto>> responseEntity = iamApi.findUserByToken(iamUri, token, token);
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getBody().getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Arrays.asList(permissionId));
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
			iamApi.addRolePermission(iamUri, rolePermissionDto);
		}
	}

	public static URI getIamUri(GlobalProperties globalProperties, String projectName) {
		String rootPath = getRootPath(globalProperties);
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		return iamUri;
	}

	private static String getRootPath(GlobalProperties globalProperties) {
		return globalProperties.getProject().getRootPath();
	}


	/**
	 * 添加项目权限
	 * @param globalProperties
	 * @param iamApi
	 * @param projectName
	 */
	public static void addProjectIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName, String projectAsName) {
		URI iamUri = getIamUri(globalProperties, projectName);
		//0. 获取用户信息
		String token = TokenUtil.getToken();
		if (StrUtil.isEmpty(token)) {
			throw new DasException("用户未登录！！！");
		}
		ResponseEntity<DasResponse<IamAccountDto>> responseEntity = iamApi.findUserByToken(iamUri, token, token);
		if (Objects.isNull(responseEntity.getBody())) {
			throw new DasException("用户信息获取失败");
		}
		// 1.校验权限类型是否存在
		DasResponse<IamTypeDto> iamTypeResponse = iamApi.findTypeByCode(iamUri, globalProperties.getIam().getProjectPermissionTypeCode()).getBody();
		if (Objects.isNull(iamTypeResponse) || !iamTypeResponse.getCode().equals(0)) {
			throw new DasException("配置项目权限管理的权限类型 [" + globalProperties.getIam().getProjectPermissionTypeCode() + "] 不存在");
		}

		// 2.添加权限
		PermissionsDto permissionsDto = new PermissionsDto();
		String permissionId = StrUtil.getPrimaryKey();
		permissionsDto.setId(permissionId);
		permissionsDto.setType(iamTypeResponse.getData());
		permissionsDto.setCode(projectName);
		permissionsDto.setName(projectAsName);
		iamApi.addPermissions(iamUri, permissionsDto);
		// 给当前用户绑定该权限
		List<IamAccountDto.RoleEntity> roleEntities = responseEntity.getBody().getData().getRoles();
		RolePermissionDto rolePermissionDto = new RolePermissionDto();
		rolePermissionDto.setPermissionGroupId(Collections.singletonList(permissionId));
		roleEntities = roleEntities.stream().filter(item -> !"root".equals(item.getCode())).toList();
		for (IamAccountDto.RoleEntity roleEntity : roleEntities) {
			String roleId = roleEntity.getId();
			rolePermissionDto.setRoleId(roleId);
			iamApi.addRolePermission(iamUri, rolePermissionDto);
		}
	}

}
