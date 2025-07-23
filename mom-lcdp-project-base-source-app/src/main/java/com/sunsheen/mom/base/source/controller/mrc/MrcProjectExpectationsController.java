package com.sunsheen.mom.base.source.controller.mrc;

import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.service.MrcProjectExpectationsService;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "资源管理")
@Slf4j
@RestController
@RequestMapping("mrc-mrcProjectExpectations")
@RequiredArgsConstructor
public class MrcProjectExpectationsController {

	public final MrcProjectExpectationsService mrcProjectExpectationsService;

//	@Operation(summary = "查询所有场景单元")
//	@GetMapping("list")
//	public Restful list() {
//		return sceneUnitService.findAll();
//	}

	@Operation(summary = "分页查询所有的期望")
	@GetMapping("find")
	public Restful findAll(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAll(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的管控视图")
	@GetMapping("findControlView")
	public Restful findAllControlView(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAllControlView(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的角色")
	@GetMapping("findMrcRole")
	public Restful findAllMrcRole(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAllMrcRole(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的业务对象")
	@GetMapping("findBusinessGather")
	public Restful findAllBusinessGather(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAllBusinessGather(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的业务文档")
	@GetMapping("findDocGather")
	public Restful findDocGather(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findDocGather(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的管控指标")
	@GetMapping("findControlIndex")
	public Restful findControlIndex(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findControlIndex(resourceLimitDto);
	}

	@Operation(summary = "分页查询所有的视图单元")
	@GetMapping("find")
	public Restful findAllControlViewUnit(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAllControlViewUnit(resourceLimitDto);
	}


//	@Operation(summary = "通过id查询某一场景单元的详细信息")
//	@GetMapping("find-details/{id}")
//	public Restful<SceneUnitDetailsVo> findById(@PathVariable("id") String id) {
//		return sceneUnitService.findById(id);
//	}
//
//	@Operation(summary = "编辑某一场景单元信息(场景单元名字和描述)")
//	@PutMapping("/edit")
//	public Restful<?> editSceneUnit(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
//		return sceneUnitService.editSceneUnit(id, name, description);
//	}
//
//	@Operation(summary = "点击左侧树时，只展示当前节点下的数据")
//	@GetMapping("find-by-tree")
//	public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
//		return sceneUnitService.findByTree(resourceLimitDto);
//	}
//
//	@Operation(summary = "查询所有场景单元详情")
//	@GetMapping("find-all")
//	public Restful<List<SceneMetadata>> findAllDetails() {
//		return sceneUnitService.findAllDetails();
//	}
}
