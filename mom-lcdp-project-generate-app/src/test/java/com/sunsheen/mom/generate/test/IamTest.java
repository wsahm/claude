/**
 *
 */
package com.sunsheen.mom.generate.test;

import org.springframework.beans.factory.annotation.Autowired;

import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupPermissionDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto.Permission;

import cn.hutool.core.collection.CollUtil;

/**
 * @author zhengfan
 * @date 2024年3月15日
 */
public class IamTest {
	@Autowired 
	private IamApi iamApi;
	
	public void test1() {
		addIamLogin("", "");
	}

	
	/**
     * @param projectName
     * @param pageCode
     */
    private void addIamLogin(String projectName, String pageCode) {
        // 添加权限组
        String permissionGroupCode = projectName + "System";
        PermissionGroupDto permissionGroupDto = new PermissionGroupDto();
        permissionGroupDto.setCode(projectName);
        PermissionGroupDto.PermissionGroup permissionGroup = new PermissionGroupDto.PermissionGroup();
        permissionGroup.setCode(permissionGroupCode);
        permissionGroup.setName("系统管理");
        permissionGroupDto.setPermissionGroup(permissionGroup);
        iamApi.addPermissionGroups(permissionGroupDto);
        // 添加权限
        PermissionsDto permissionsDto = new PermissionsDto();
        permissionsDto.setCode(projectName);
        Permission permission = new Permission();
        permission.setCode(pageCode);
        permission.setName("登录页面");
        permission.setResource("login");
        permissionsDto.setPermissions(CollUtil.toList(permission));
        iamApi.addPermissions(permissionsDto);
        // 添加关联关系
        PermissionGroupPermissionDto permissionGroupPermissionDto = new PermissionGroupPermissionDto();
        permissionGroupPermissionDto.setCode(projectName);
        permissionGroupPermissionDto.setPermissionCode(pageCode);
        permissionGroupPermissionDto.setPermissionGroupCode(permissionGroupCode);
        iamApi.addPermissionGroupPermission(permissionGroupPermissionDto);
    }
}
