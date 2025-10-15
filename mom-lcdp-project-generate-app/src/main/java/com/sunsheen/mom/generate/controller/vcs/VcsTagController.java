package com.sunsheen.mom.generate.controller.vcs;

import com.sunsheen.mom.generate.annotation.CheckHealth;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.generate.service.VcsTagService;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsTagController
 */
@Tag(name = "代码版本管理-版本")
@RestController
@RequestMapping("vcs/tag")
@CheckHealth
public class VcsTagController {
	private final VcsTagService vcsTagService;

	public VcsTagController(VcsTagService vcsTagService) {
		this.vcsTagService = vcsTagService;
	}

	@Operation(summary = "管理节点列表")
	@GetMapping("manager/node")
	public Restful getManagerNodes(@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken) {

		return vcsTagService.getManagerNodes(token, refreshToken);
	}

	@Operation(summary = "增加管理节点")
	@PostMapping("manager/add")
	public Restful add(@RequestBody ManagerNodeCreateDto managerNodeCreateDto,
			@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken) {

		return vcsTagService.addManagerNode(managerNodeCreateDto, token, refreshToken);
	}

	@Operation(summary = "获取部署包列表")
	@GetMapping("deploy/package/{projectName}")
	public Restful getDeployPackage(@PathVariable("projectName") String projectName, @RequestParam("type") Integer type) {
		return vcsTagService.getDeployPackage(projectName, type);
	}

	@Operation(summary = "获取部署包列表")
	@DeleteMapping("deploy/package/{appId}")
	public Restful delDeployPackage(@PathVariable("appId") String appId) {
		return vcsTagService.deleteDeployPackage(appId);
	}

	@Operation(summary = "部署部署包")
	@PostMapping("deploy/package/{appId}/{id}/{fileName}")
	public Restful delDeployPackage(@PathVariable("appId") String appId, @PathVariable("id") String id,
			@PathVariable("fileName") String fileName) {
		return vcsTagService.deploy(appId, id, fileName);
	}
}
