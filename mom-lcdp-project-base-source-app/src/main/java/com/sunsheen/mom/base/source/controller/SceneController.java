package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.SceneService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资源管理")
@RestController
@RequestMapping("scene")
@RequiredArgsConstructor
public class SceneController {

	public final SceneService sceneService;

	@Operation(summary = "查询所有的场景")
	@GetMapping("find")
	public Restful findAll(ResourceLimitDto resourceLimitDto) {
		return sceneService.findAll(resourceLimitDto);
	}

	@Operation(summary = "通过id查询某一场景的详细信息")
	@GetMapping("find-details/{id}")
	public Restful<SceneDetailsVo> findById(@PathVariable("id") String id) {
		return sceneService.findById(id);
	}


	@Operation(summary = "编辑某一场景信息(场景名字和描述)")
	@PutMapping("/edit")
	public Restful<?> editScene(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
		return sceneService.editScene(id, name, description);
	}

	@Operation(summary = "点击左侧树时，只展示当前节点下的数据")
	@GetMapping("find-by-tree")
	public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
		return sceneService.findByTree(resourceLimitDto);
	}

	@Operation(summary = "场景分类树")
	@GetMapping("/tree")
	public Restful<?> tree(TreeQueryParams params) {
		return sceneService.tree(params);
	}
}
