///**
// * 
// */
//package com.sunsheen.mom.generate.controller.vcs;
//
//import java.util.List;
//
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.service.VcsBranchService;
//import com.sunsheen.mom.version.common.pojo.BranchListDto;
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//
///**
// * @author zhengfan
// * @Date 2023年10月8日
// * @Type VcsBranchController
// */
//@Tag(name = "代码版本管理-分支")
//@RestController
//@RequestMapping("vcs/branch")
//@CheckHealth
//public class VcsBranchController {
//	
//	private final VcsBranchService vcsBranchService;
//	
//	public VcsBranchController(VcsBranchService vcsBranchService) {
//		this.vcsBranchService = vcsBranchService;
//	}
//	
//	@Operation(summary = "分支列表")
//	@GetMapping("all/{projectName}")
//	public Restful<List<BranchListDto>> all(@PathVariable("projectName") String projectName) {
//
//		return vcsBranchService.getBranchList(projectName);
//	}
//}
