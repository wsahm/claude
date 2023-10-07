/**
 * 
 */
package com.sunsheen.mom.generate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.CommitListDto;
import com.sunsheen.mom.generate.service.LogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogController
 */
@Tag(name = "代码日志管理")
@RestController
@RequestMapping("/log")
public class LogController {
	
	private LogService logService;
	
	public LogController(LogService logService) {
		this.logService = logService;
	}
	
	
	@Operation(summary = "提交历史")
	@GetMapping("/commit/history")
	public Restful getCommitHistory(@RequestBody CommitListDto commitListDto) {
		
		return logService.getCommitHistory(commitListDto);
	}
	

}
