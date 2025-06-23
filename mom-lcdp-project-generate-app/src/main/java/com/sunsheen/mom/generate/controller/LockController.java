/**
 *
 */
package com.sunsheen.mom.generate.controller;

import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.LockService;

/**
 * @author zhengfan
 * @date 2025年5月14日
 */
@Tag(name = "锁管理")
@RestController
@RequestMapping("/lock")
public class LockController {
	private final LockService lockService;

	public LockController(LockService lockService) {
		this.lockService = lockService;
	}

	/**
	 * 获取锁
	 * @param projectName
	 * @return
	 */
	@Operation(summary = "获取锁")
	@GetMapping("get")
	public Restful<Boolean> get(@RequestParam("projectName") String projectName, @RequestParam(name = "code", required = false, defaultValue = "") String code) {
		String account = JWTUtil.getJwtPayload().getAccount();
		return lockService.getLock(projectName, code, account);
	}

	/**
	 * 释放锁
	 * @param projectName
	 * @param code
	 * @return
	 */
	@Operation(summary = "释放锁")
	@DeleteMapping("release")
	public Restful<Boolean> release(@RequestParam("projectName") String projectName, @RequestParam(name = "code", required = false, defaultValue = "") String code) {
		String account = JWTUtil.getJwtPayload().getAccount();
		return lockService.release(projectName, code, account);
	}

	/**
	 * 延长锁过期时间
	 * @param projectName
	 * @param code
	 * @return
	 */
	@Operation(summary = "延长锁过期时间")
	@GetMapping("extend")
	public Restful<Boolean> extend(@RequestParam("projectName") String projectName, @RequestParam(name = "code", required = false, defaultValue = "") String code) {
		return lockService.extend(projectName, code);
	}

}
