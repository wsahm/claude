package com.sunsheen.mom.base.source.controller;

import java.util.List;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.service.PageComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "资源管理")
@RestController
@RequestMapping("page-component")
@RequiredArgsConstructor
public class PageComponentController {

	public final PageComponentService pageComponentService;

	@Operation(summary = "查询所有的页面组合构件")
	@GetMapping("find")
	public Restful findAll() {
		return pageComponentService.findAll();
	}

	@Operation(summary = "分页查询页面构件")
	@GetMapping("find-page")
	public Restful<List<PageComponentVo>> findPage(ComponentLimitDto limitDto) {
		return pageComponentService.findAll(limitDto);
	}

	@Operation(summary = "查询页面组件详情")
	@GetMapping("find-details")
	public Restful<?> findDetails(@RequestParam("id") String id) {
		return pageComponentService.findDetails(id);
	}

	@Operation(summary = "查询页面构件的树")
	@GetMapping("tree")
	public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
		return pageComponentService.tree(params);
	}

	@Operation(summary = "编辑")
	@PutMapping("edit")
	public Restful<?> edit(@RequestParam("id") String id, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "description", required = false) String description) {
		return pageComponentService.edit(id, name, description);
	}

	@Operation(summary = "获取该组合组件下的页面逻辑流")
	@GetMapping("find-page-flow")
	public Restful<?> findPageFlow(@RequestParam("pageId") String pageId) {
		return pageComponentService.findPageFlow(pageId);
	}

}
