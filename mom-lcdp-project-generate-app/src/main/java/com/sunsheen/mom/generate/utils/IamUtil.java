/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.pojo.dto.das.DasResponse;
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

	public static void deleteIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			List<String> codeList) {
		String rootPath = globalProperties.getProject().getRootPath();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		if (CollUtil.isEmpty(codeList)) {
			return;
		}
		for (String code : codeList) {
			if (code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
				iamApi.delPermission(iamUri, code);
			}
		}
	}

	public static void deleteIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String code) {
		String rootPath = globalProperties.getProject().getRootPath();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		iamApi.delPermission(iamUri, code);
	}

	public static void addIamPermissionGroup(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode, String sceneName) {
		String rootPath = globalProperties.getProject().getRootPath();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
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

	public static void addIamPermission(GlobalProperties globalProperties, IamApi iamApi, String projectName,
			String sceneCode, String pageCode, String pageName) {
		String rootPath = globalProperties.getProject().getRootPath();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		PermissionsDto parent = iamApi.findPermissionByCode(iamUri, sceneCode).getBody().getData();
		IamTypeDto iamTypeDto = iamApi.findTypeByCode(iamUri, projectName).getBody().getData();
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

}
