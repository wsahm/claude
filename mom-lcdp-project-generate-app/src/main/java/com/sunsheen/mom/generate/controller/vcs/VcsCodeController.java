//package com.sunsheen.mom.generate.controller.vcs;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.annotation.CheckProjectExist;
//import com.sunsheen.mom.generate.service.VcsCodeService;
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//
//@Tag(name = "代码版本管理")
//@RestController
//@RequestMapping("vcs/code")
//@CheckHealth
//public class VcsCodeController {
//	private static final Logger logger = LoggerFactory.getLogger(VcsCodeController.class);
//	
//	private final VcsCodeService vcsCodeService;
//
//	public VcsCodeController(VcsCodeService vcsCodeService) {
//		this.vcsCodeService = vcsCodeService;
//	}
//
//	@Operation(summary = "推送代码")
//	@CheckProjectExist
//	@PostMapping("push/{projectName}")
//	public Restful push(@PathVariable("projectName") String projectName, @RequestParam("commitMsg") String commitMsg,
//			@RequestParam("account") String account) {
//		long start = System.currentTimeMillis();
//		Restful restful = vcsCodeService.push(projectName, commitMsg, account);
//		long end = System.currentTimeMillis();
//		if (logger.isDebugEnabled()) {
//			logger.debug("出码与提交耗时："+ (end - start));
//		}
//		return restful;
//	}
//}
