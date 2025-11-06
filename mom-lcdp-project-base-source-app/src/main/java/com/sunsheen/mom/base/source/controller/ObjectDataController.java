package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.vo.ObjectDataVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.ObjectDataService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@Tag(name = "对象数据管理")
@Slf4j
@RestController
@RequestMapping("object-data")
@RequiredArgsConstructor
public class ObjectDataController {

	private final ObjectDataService objectDataService;

	@Operation(summary = "查询对象数据")
	@GetMapping("find")
	public Restful find(ResourceLimitDto resourceLimitDto) {
		return objectDataService.find(resourceLimitDto);
	}

	@Operation(summary = "查询服务数据")
	@GetMapping("find-service")
	public Restful<?> findService(ResourceLimitDto resourceLimitDto) {
		return objectDataService.findService(resourceLimitDto);
	}

	@Operation(summary = "通过id查询某一对象的详细信息")
	@GetMapping("find-details/object/{id}")
	public Restful<ObjectDataVo> findObjectById(@PathVariable("id") String id) {
		return objectDataService.findObjectById(id);
	}

	@Operation(summary = "通过id查询某一服务的详细信息")
	@GetMapping("find-details/service/{id}")
	public Restful<ObjectDataVo> findServiceById(@PathVariable("id") String id) {
		return objectDataService.findServiceById(id);
	}

	@Operation(summary = "查询对象页面左侧树")
	@GetMapping("find-tree")
	public Restful<Map<String, Integer>> findTree() {
		return objectDataService.findTree();
	}

	@Operation(summary = "编辑某一对象信息")
	@PutMapping("/edit/object")
	public Restful<?> editObject(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
		return objectDataService.editObject(id, name, description);
	}

	@Operation(summary = "编辑某一服务信息")
	@PutMapping("/edit/service")
	public Restful<?> editService(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
		return objectDataService.editService(id, name, description);
	}

	@Operation(summary = "获取全部数据对象")
	@GetMapping("/find-all/data")
	public Restful<?> findAllData() {
		return objectDataService.findAllData();
	}

    @Operation(summary = "获取全部角色")
    @GetMapping("/find-all/role")
    public Restful<?> findAllRole() {
        return objectDataService.findAllRole();
    }
}
