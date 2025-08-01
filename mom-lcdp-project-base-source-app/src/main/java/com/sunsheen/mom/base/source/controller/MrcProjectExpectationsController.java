package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.vo.HistoricalBindVo;
import com.sunsheen.mom.base.source.service.MrcProjectExpectationsService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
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
	@GetMapping("findAllControlViewUnit")
	public Restful findAllControlViewUnit(ResourceLimitDto resourceLimitDto) {
		return mrcProjectExpectationsService.findAllControlViewUnit(resourceLimitDto);
	}

	@Operation(summary = "给历史数据绑定二级树")
	@PostMapping("HistoricalBind")
	public Restful historicalBind(@RequestBody HistoricalBindVo historicalBindVo) {
		return mrcProjectExpectationsService.HistoricalBind(historicalBindVo);
	}
	@Operation(summary = "领域模型二级树接口")
	@GetMapping("secondaryTreeInterface")
	public Restful secondaryTreeInterface() {
		return mrcProjectExpectationsService.secondaryTreeInterface();
	}

}
