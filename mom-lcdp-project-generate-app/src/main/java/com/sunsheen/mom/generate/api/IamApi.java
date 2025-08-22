package com.sunsheen.mom.generate.api;

import java.net.URI;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.iam.RolePermissionDto;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type DasIamApi
 */
@FeignClient(name = "das-iam", url = "EMPTY")
public interface IamApi {
	/**
	 * 权限类型添加
	 *
	 * @param iamTypeDto
	 * @return
	 */
	@PostMapping(value = "/type/add")
	ResponseEntity<DasResponse<IamTypeDto>> addType(URI uri, @RequestBody IamTypeDto iamTypeDto);

	@GetMapping("/navigation/find")
	ResponseEntity<DasResponse<?>> findNavigation(URI uri,@RequestParam("type") String type,
			@RequestParam("account") String account);

	/**
	 * 复制导航数据。会级联复制“类型、权限、角色权限”三种数据。
	 * 
	 * @param uri
	 * @param fromType 类型code
	 * @param toType   目标code，应用标识。
	 * @param toName   目标名，应用名名。
	 * @return
	 */
	@PostMapping(value = "/navigation/copy")
	ResponseEntity<DasResponse<Boolean>> copyNavigation(URI uri, @RequestParam(value = "fromType") String fromType,
			@RequestParam(value = "toType") String toType, @RequestParam(value = "toName") String toName);

	/**
	 * 根据权限类型查询权限树
	 */
	@GetMapping(value = "/permission/find-tree")
	ResponseEntity<DasResponse<List<PermissionsDto>>> findPermissionByType(URI uri,
			@RequestParam(value = "typeId") String typeId);

	/**
	 * 根据code获取权限类型
	 */
	@GetMapping(value = "/type/find-code/{code}")
	ResponseEntity<DasResponse<IamTypeDto>> findTypeByCode(URI uri, @PathVariable("code") String code);

	/**
	 * 根据code删除权限类型
	 */
	@DeleteMapping(value = "/type/delete-code/{code}")
	ResponseEntity<DasResponse> delTypeByCode(URI uri, @PathVariable("code") String code);

	/**
	 * 根据code删除权限
	 */
	@DeleteMapping(value = "/permission/delete-code-type/{code}/{typeCode}")
	ResponseEntity<DasResponse> delPermission(URI uri, @PathVariable("code") String code,
			@PathVariable("typeCode") String typeCode);

	/**
	 * 根据code获取权限
	 */
	@GetMapping(value = "/permission/find-code-type/{code}/{typeCode}")
	ResponseEntity<DasResponse<PermissionsDto>> findPermissionByCode(URI uri, @PathVariable("code") String code,
			@PathVariable("typeCode") String typeCode);

	/**
	 * 添加权限
	 */
	@PostMapping(value = "/permission/create")
	ResponseEntity<DasResponse> addPermissions(URI uri, @RequestBody PermissionsDto permissionsDto);

	/**
	 * 添加角色权限关联关系
	 */
	@PostMapping(value = "/role/bind-add")
	ResponseEntity<DasResponse> addRolePermission(URI uri, @RequestBody RolePermissionDto rolePermissionDto);

	/**
	 * 修改权限
	 */
	@PostMapping(value = "/permission/update")
	ResponseEntity<DasResponse> updPermission(URI uri, @RequestBody PermissionsDto permissionsDto);

	/**
	 * 从Token获取用户信息
	 */
	@GetMapping(value = "/token/user")
	ResponseEntity<DasResponse<IamAccountDto>> findUserByToken(URI uri, @RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

    /**
     * 获取类型下全部权限
     */
    @GetMapping(value = "/permission/find-all")
    DasResponse<List<PermissionsDto> > findAllPermission(URI uri, @RequestParam("typeId") String typeId);
    /**
     * 获取类型下全部权限
     */
    @GetMapping(value = "/permission/codes-by-account-and-type")
    DasResponse<List<String> > codesByAccountAndType(URI uri, @RequestParam("account") String account, @RequestParam("type") String type);

}
