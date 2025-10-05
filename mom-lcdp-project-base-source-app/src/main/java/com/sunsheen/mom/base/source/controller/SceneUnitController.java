package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "场景单元管理")
@Slf4j
@RestController
@RequestMapping("scene-unit")
@RequiredArgsConstructor
public class SceneUnitController {

	public final SceneUnitService sceneUnitService;

	@Operation(summary = "查询所有场景单元")
	@GetMapping("list")
	public Restful list() {
		return sceneUnitService.findAll();
	}

	@Operation(summary = "分页查询所有的场景单元")
	@GetMapping("find")
	public Restful findAll(ResourceLimitDto resourceLimitDto) {
		return sceneUnitService.findAll(resourceLimitDto);
	}

	@Operation(summary = "通过id查询某一场景单元的详细信息")
	@GetMapping("find-details/{id}")
	public Restful<SceneUnitDetailsVo> findById(@PathVariable("id") String id) {
		return sceneUnitService.findById(id);
	}

	@Operation(summary = "编辑某一场景单元信息(场景单元名字和描述)")
	@PutMapping("/edit")
	public Restful<?> editSceneUnit(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
		return sceneUnitService.editSceneUnit(id, name, description);
	}

	@Operation(summary = "点击左侧树时，只展示当前节点下的数据")
	@GetMapping("find-by-tree")
	public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
		return sceneUnitService.findByTree(resourceLimitDto);
	}

	@Operation(summary = "查询所有场景单元详情")
	@GetMapping("find-all")
	public Restful<List<SceneMetadata>> findAllDetails() {
		return sceneUnitService.findAllDetails();
	}

	@Operation(summary = "场景分类树")
	@GetMapping("/tree")
	public Restful<?> tree(TreeQueryParams params) {
		return sceneUnitService.tree(params);
	}

    @Operation(summary = "推荐与场景单元相似的，并给出场景单元下的页面和页面逻辑流")
    @GetMapping("/recommend")
    public Restful<List<ComponentTreeVo>> recommend(@RequestParam("keyword") String keyword) {
        return sceneUnitService.recommend(keyword);
    }
}
