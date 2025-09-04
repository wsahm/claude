package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.service.BusinessComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Tag(name = "业务构件管理")
@RestController
@RequestMapping("business-component")
@RequiredArgsConstructor
public class BusinessComponentController {

	private final BusinessComponentService businessComponentService;

	@Operation(summary = "查找业务构件的树")
	@GetMapping("tree")
	public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
		return businessComponentService.tree(params);
	}

	@Operation(summary = "分页查询业务构件")
	@GetMapping("find-page")
	public Restful<?> findPage(ComponentLimitDto limitDto) {
		return businessComponentService.findAll(limitDto);
	}

	@Operation(summary = "获取全部业务构件")
	@GetMapping("find-all")
	public Restful<?> findAll() {
		return businessComponentService.findAll();
	}

	@Operation(summary = "根据id查询业务构件")
	@GetMapping("/find-detail/{id}")
	public Restful<?> findById(@PathVariable("id") String id) {
		return businessComponentService.find(id);
	}

	@Operation(summary = "更新服务装配构件")
	@PutMapping("/edit")
	public Restful<?> updateComponent(ResourceVo resourceVo) {
		return businessComponentService.update(resourceVo);
	}

}
