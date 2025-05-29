package com.sunsheen.mom.generate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.service.PmService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "作业流管理")
@RestController
@RequestMapping("pm")
@CheckHealth
public class PmController {

	private final PmService pmService;

	public PmController(PmService pmService) {
		this.pmService = pmService;
	}

	@Operation(summary = "新增作业流定义")
	@PostMapping("definition")
	public Restful createDefinition(@RequestBody DefinitionDto definitionDto) {
		return pmService.createDefinition(definitionDto);
	}

	@Operation(summary = "获取作业流定义")
	@GetMapping("definition")
	public Restful findDefinition(@RequestParam("projectName") String projectName,
			@RequestParam(value = "unitCode", required = false) String unitCode) {
		return pmService.findDefinition(projectName, unitCode);
	}
}
