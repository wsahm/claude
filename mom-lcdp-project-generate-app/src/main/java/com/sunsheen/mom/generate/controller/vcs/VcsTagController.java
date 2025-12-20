package com.sunsheen.mom.generate.controller.vcs;

import com.sunsheen.mom.generate.annotation.CheckHealth;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

import java.io.File;
import java.io.IOException;
import java.net.UnknownHostException;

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
	public Restful getManagerNodes(@RequestParam("type") Integer type,
                                   @RequestHeader("das-access-token") String token,
                                   @RequestHeader("das-access-refresh-token") String refreshToken) {

		return vcsTagService.getManagerNodes(token, refreshToken, type);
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

	@Operation(summary = "删除部署包")
	@DeleteMapping("deploy/package/{appId}")
	public Restful delDeployPackage(@PathVariable("appId") String appId,
                                    @RequestParam(name = "repositoryName", required = false) String repositoryName) {
		return vcsTagService.deleteDeployPackage(appId, repositoryName);
	}

	@Operation(summary = "部署部署包")
	@PostMapping("deploy/package")
	public Restful delDeployPackage(@RequestParam("appId") String appId,
                                    @RequestParam("id") String id,
                                    @RequestParam("fileName") String fileName,
                                    @RequestParam("type") Integer type) {
		return vcsTagService.deploy(appId, id, fileName, type);
	}

    @Operation(summary = "下载部署包")
    @GetMapping("download/{projectName}/{appId}/{type}")
    public ResponseEntity download(@PathVariable("projectName") String projectName,
                                   @PathVariable("appId") String appId,
                                   @PathVariable("type") Integer type) {
        Restful<File> fileRestful = vcsTagService.download(projectName, appId, type);
        if (fileRestful.getCode() == Restful.CODE_ERROR) {
            return ResponseEntity.status(500).body(fileRestful.getMsg());
        }
        // 创建文件资源
        FileSystemResource resource = new FileSystemResource(fileRestful.getData());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileRestful.getData().getName());
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body("内部错误,下载失败");
    }

    @Operation(summary = "部署至工控网")
    @GetMapping("deploy/package/{projectName}/{appId}/{type}")
    public Restful deployIndustrial(@PathVariable("projectName") String projectName,
                          @PathVariable("appId") String appId,
                          @PathVariable("type") Integer type) throws UnknownHostException {
        return vcsTagService.deployIndustrial(appId, projectName, type);
    }
}
