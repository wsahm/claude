package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.service.ServiceComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Tag(name = "服务构件管理")
@RestController
@RequestMapping("service-component")
@RequiredArgsConstructor
public class ServiceComponentController {

	private final ServiceComponentService serviceComponentService;

	@Operation(summary = "查找业务构件的树")
	@GetMapping("tree")
	public Restful<ComponentTreeVo> tree() {
		return serviceComponentService.tree();
	}

	@Operation(summary = "分页查询业务构件")
	@GetMapping("find-page")
	public Restful<?> findPage(ComponentLimitDto limitDto) {
		return serviceComponentService.findAll(limitDto);
	}

	@Operation(summary = "更新服务装配构件")
	@PutMapping("/edit")
	public Restful<?> updateComponent(ResourceVo resourceVo) {
		return serviceComponentService.update(resourceVo);
	}


	@Operation(summary = "根据id查询业务构件")
	@GetMapping("/find-detail/{id}")
	public Restful<?> findById(@PathVariable("id") String id) {
		return serviceComponentService.find(id);
	}

}
