/**
 *
 */
package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.service.FactoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @date 2025年5月29日
 */
@Tag(name = "工厂管理")
@RestController
@RequestMapping("factory")
@CheckHealth
public class FactoryController {
	
	private final FactoryService factoryService;
	
	public FactoryController(FactoryService factoryService) {
		this.factoryService = factoryService;
	}

	@ValidatorLock
	@Log(msg = "新建工厂", type = OperateLogTypeEnums.CREATE)
	@Operation(summary = "新建工厂")
	@PostMapping("create")
	public Restful<?> create(@RequestBody AddDto addDto) {
		return factoryService.create(addDto);
	}

	@ValidatorLock
	@Log(msg = "重命名工厂", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "工厂重命名")
	@PostMapping("/rename")
	public Restful rename(@RequestBody RenameDto renameDto) {
		return factoryService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
	}

}
