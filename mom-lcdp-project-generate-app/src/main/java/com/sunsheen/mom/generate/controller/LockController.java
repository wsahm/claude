/**
 *
 */
package com.sunsheen.mom.generate.controller;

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
@RestController
@RequestMapping("/lock")
public class LockController {
	private final LockService lockService;

	public LockController(LockService lockService) {
		this.lockService = lockService;
	}

	/**
	 * TODO 之后换为token
	 * 
	 * @param projectName
	 * @return
	 */
	@GetMapping("get")
	public Restful<Boolean> get(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
			@RequestParam("account") String account, @RequestParam("timestamp") String timestamp) {
		return lockService.getLock(projectName, code, account, timestamp);
	}

	@DeleteMapping("release")
	public Restful<Boolean> release(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
			@RequestParam("account") String account) {
		return lockService.release(projectName, code, account);
	}

}
