package com.sunsheen.mom.generate.controller.vcs;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.VcsCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "代码版本管理")
@RestController
@RequestMapping("vcs/code")
@CheckHealth
public class VcsCodeController {

	private final VcsCodeService vcsCodeService;

	public VcsCodeController(VcsCodeService vcsCodeService) {
		this.vcsCodeService = vcsCodeService;
	}

	@Operation(summary = "推送代码")
	@PostMapping("push/{projectName}")
	public Restful push(@PathVariable("projectName") String projectName, @RequestParam("commitMsg") String commitMsg,
			@RequestParam("account") String account) {
		long start = System.currentTimeMillis();
		Restful restful = vcsCodeService.push(projectName, commitMsg, account);
		long end = System.currentTimeMillis();
		System.out.println("耗时："+ (end - start));
		return restful;
	}
}
