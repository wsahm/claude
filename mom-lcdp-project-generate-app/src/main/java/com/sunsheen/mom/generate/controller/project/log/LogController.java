/**
 *
 */
package com.sunsheen.mom.generate.controller.project.log;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.LogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
@Tag(name = "日志管理")
@RequestMapping("/log")
@RestController
public class LogController {
	private final LogService logService;

	public LogController(LogService logService) {
		this.logService = logService;
	}

	@Operation(summary = "获取日志信息")
	@GetMapping("/{projectName}")
	public Restful log(@PathVariable("projectName") String projectName,
			@RequestParam(value = "pageNum", required = false) Integer pageNum,
			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
		return logService.list(projectName, pageNum, pageSize);
	}

}
