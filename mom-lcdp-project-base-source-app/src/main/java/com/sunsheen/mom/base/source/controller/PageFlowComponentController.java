package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
@Tag(name = "页面逻辑流构件管理")
@RestController
@RequestMapping("page-flow-component")
@RequiredArgsConstructor
public class PageFlowComponentController {

	private final PageFlowComponentService pageFlowComponentService;

	@Operation(summary = "查询所有页面逻辑流")
	@GetMapping("find-all")
	public Restful<?> findAll() {
		return pageFlowComponentService.findAll();
	}

	@Operation(summary = "分页查询页面逻辑流构件")
	@GetMapping("find-page")
	public Restful<List<PageFlowComponentVo>> findPage(ComponentLimitDto limitDto) {
		return pageFlowComponentService.findAll(limitDto);
	}

	@Operation(summary = "查询页面逻辑流构件详情")
	@GetMapping("find-details")
	public Restful<?> findDetails(@RequestParam("id") String id) {
		return pageFlowComponentService.findDetails(id);
	}

	@Operation(summary = "查询页面逻辑流构件树")
	@GetMapping("tree")
	public Restful<ComponentTreeVo> tree() {
		return pageFlowComponentService.tree();
	}

	@Operation(summary = "按照域分类查询页面逻辑流树")
	@GetMapping("tree-by-domain")
	public Restful<ComponentTreeVo> treeByDomain() {
		return pageFlowComponentService.treeByDomain();
	}

	@Operation(summary = "编辑")
	@PutMapping("edit")
	public Restful<?> edit(@RequestParam("id") String id, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "description", required = false) String description) {
		return pageFlowComponentService.edit(id, name, description);
	}

	@Operation(summary = "获取base.js文件")
	@GetMapping("/find-base-js")
	public ResponseEntity<?> findBaseJs() {
		return pageFlowComponentService.findBaseJs();
	}
}
