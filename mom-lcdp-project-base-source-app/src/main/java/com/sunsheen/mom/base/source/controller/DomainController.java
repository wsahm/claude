package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.service.DomainService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("domain")
@RequiredArgsConstructor
public class DomainController {

	private final DomainService domainService;

	@Operation(summary = "业务域树")
	@GetMapping("/classify")
	public Restful classify() {
		return domainService.classify();
	}

	@Operation(summary = "查询业务域")
	@GetMapping("find-all")
	public Restful findAll(ComponentLimitDto limitDto) {
		return domainService.findAll(limitDto);
	}

	@Operation(summary = "统计各大域下的所有资源总数")
	@GetMapping("count-class")
	public Restful count(@RequestParam(value = "skip", required = false) List<String> skip) {
		return domainService.count(skip);
	}

	@Operation(summary = "以域为根节点,构造其下所有节点的树形结构，查询标准部分")
	@GetMapping("tree")
	public Restful tree(@RequestParam(value = "skip", required = false) List<String> skip,@RequestParam(value = "onlyDomain", defaultValue = "false") Boolean onlyDomain, @RequestParam(value = "condition", required = false) String condition) {
		if (null == condition) {condition = "";}
		return domainService.tree(skip, condition, onlyDomain);
	}

	@Operation(summary = "以域为根节点,构造其下所有节点的树形结构，最外层使用行业分类")
	@GetMapping("tree-industry")
	public Restful treeIndustry(@RequestParam(value = "skip", required = false) List<String> skip, @RequestParam(value = "condition", required = false) String condition, @RequestParam("id") String id) {
		if (null == condition) {condition = "";}
		return domainService.treeIndustry(skip, condition, id);
	}

	@Operation(summary = "获取除了标准的类型")
	@GetMapping("/domain-type-tree")
	public Restful<List<Industry>> getType() {
		return domainService.getType();
	}

	@Operation(summary = "创建业务域")
	@PostMapping("create")
	public Restful create(@RequestBody Resource resource) {
		return domainService.create(resource);
	}

	@Operation(summary = "更新业务域")
	@PostMapping("update")
	public Restful update(@RequestBody Resource resource) {
		return domainService.update(resource);
	}

	@Operation(summary = "查询此业务域的关联关系")
	@GetMapping("reference/{id}")
	public Restful findReference(@PathVariable("id") String id) {
		return domainService.findReference(id);
	}

	@Operation(summary = "删除业务域")
	@DeleteMapping("delete/{id}")
	public Restful delete(@PathVariable("id") String id) {
		return domainService.delete(id);
	}


}
