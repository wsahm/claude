package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;
import com.sunsheen.mom.generate.service.FactoryProcessService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "工厂业务流程管理")
@RestController
@RequestMapping("factory-process")
@CheckHealth
public class FactoryProcessController {

	private final FactoryProcessService factoryService;

	public FactoryProcessController(FactoryProcessService factoryService) {
		this.factoryService = factoryService;
	}

	@Operation(summary = "获取工厂业务流程内容")
	@GetMapping("get")
	public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return factoryService.get(projectName, code);
	}

	@ValidatorLock
	@Log(msg = "新建工厂业务流程", type = OperateLogTypeEnums.CREATE)
	@Operation(summary = "新建工厂业务流程")
	@PostMapping("create")
	public Restful create(@RequestBody AddDto addDto) {
		return factoryService.create(addDto);
	}

	@ValidatorLock
	@Log(msg = "保存工厂业务流程", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "保存工厂业务流程")
	@PostMapping("save")
	public Restful save(@RequestBody FactoryProcessDto saveDto) {
		return factoryService.save(saveDto);
	}

	@ValidatorLock
	@Log(msg = "删除工厂业务流程", type = OperateLogTypeEnums.DELETE)
	@Operation(summary = "删除工厂业务流程")
	@DeleteMapping("delete")
	public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return factoryService.delete(projectName, code);
	}

	@ValidatorLock
	@Log(msg = "保存系统工厂业务流程", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "工厂业务流程重命名")
	@PostMapping("/rename")
	public Restful rename(@RequestBody RenameDto renameDto) {
		return factoryService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
	}

}
