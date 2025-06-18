package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.service.BusinessFlowComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "业务逻辑流构件管理")
@RestController
@RequestMapping("business-flow-component")
@RequiredArgsConstructor
public class BusinessFlowComponentController {

	private final BusinessFlowComponentService businessFlowComponentService;

	@Operation(summary = "查询所有页面逻辑流")
	@GetMapping("find-all")
	public Restful<List<Resource>> findAll() {
		return businessFlowComponentService.findAll();
	}

	@Operation(summary = "分页查询页面逻辑流构件")
	@GetMapping("find-page")
	public Restful<List<PageFlowComponentVo>> findPage(ComponentLimitDto limitDto) {
		return businessFlowComponentService.findAll(limitDto);
	}

	@Operation(summary = "查询页面逻辑流构件详情")
	@GetMapping("find-details")
	public Restful<PageFlowComponentVo> findDetails(@RequestParam("id") String id) {
		return businessFlowComponentService.findDetails(id);
	}

	@Operation(summary = "查询页面逻辑流构件树")
	@GetMapping("tree")
	public Restful<ComponentTreeVo> tree() {
		return businessFlowComponentService.tree();
	}

	@Operation(summary = "编辑")
	@PutMapping("edit")
	public Restful<?> edit(@RequestParam("id") String id, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "description", required = false) String description) {
		return businessFlowComponentService.edit(id, name, description);
	}

	@Operation(summary = "删除业务构件")
	@DeleteMapping("/delete")
	public Restful<?> deleteComponent(@RequestParam("id") String id) {
		return businessFlowComponentService.delete(id);
	}

	@Operation(summary = "批量删除资源")
	@DeleteMapping("delete-list")
	public Restful<?> deleteList(@RequestBody List<String> list) {
		list.forEach(businessFlowComponentService::delete);
		return Restful.builder().msg("删除成功").build();
	}
}
