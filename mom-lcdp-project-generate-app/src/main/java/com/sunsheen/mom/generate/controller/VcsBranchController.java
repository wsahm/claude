/**
 * 
 */
package com.sunsheen.mom.generate.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.VcsBranchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchController
 */
@Tag(name = "代码版本管理-分支")
@RestController
@RequestMapping("vcs/branch")
public class VcsBranchController {
	@Autowired
	private VcsBranchService vcsBranchService;
	
	@Operation(summary = "分支列表")
	@GetMapping("all/{projectName}")
	public Restful push(@PathVariable("projectName") String projectName) {

		return vcsBranchService.getBranchList(projectName);
	}
}
