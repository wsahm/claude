package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.task.service.Userservice;
import com.sunsheen.mom.task.utils.Result;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 
 * @author xiangwei
 * @Type UserController
 */
@RestController
@RequestMapping("user")
@Tag(name = "用户相关")
public class UserController {
	@Autowired
	@Qualifier("iamUserService")
	private Userservice userservice;

	@Operation(summary = "可分配用户列表")
	@GetMapping("all")
	public Restful getUserList(@RequestParam(required = false, value = "projectName") String projectName,
							   @RequestParam(required = false, value = "roleCode") String roleCode) {

		return userservice.getUserList(projectName, roleCode);
	}

	@Operation(summary = "当前用户角色列表")
	@GetMapping("role")
	public Restful getRoleList(@RequestParam(required = false, value = "userId") String userId) {

		return userservice.getRoleList(userId);
	}

	@GetMapping("getUserInfoById/{userId}")
	public Result getUserInfoById(@PathVariable("userId") String userId) {
		if (CharSequenceUtil.isNotEmpty(userId)) {
			return new Result(HttpStatus.HTTP_OK, "查询成功", userservice.getUserInfoById(userId));
		}
		return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);
	}
}
