///**
// * 
// */
//package com.sunsheen.mom.generate.controller.vcs;
//
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.pojo.dto.vcs.CommitListDto;
//import com.sunsheen.mom.generate.service.VcsLogService;
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//
///**
// * @author zhengfan
// * @Date 2023年10月7日
// * @Type LogController
// */
//@Tag(name = "代码日志管理")
//@RestController
//@RequestMapping("vcs/log")
//@CheckHealth
//public class VcsLogController {
//
//	private VcsLogService vcsLogService;
//
//	public VcsLogController(VcsLogService vcsLogService) {
//		this.vcsLogService = vcsLogService;
//	}
//
//	@Operation(summary = "提交历史")
//	@GetMapping("/commit/history")
//	public Restful getCommitHistory(CommitListDto commitListDto) {
//
//		return vcsLogService.getCommitHistory(commitListDto);
//	}
//
//}
