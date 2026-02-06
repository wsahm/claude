package com.sunsheen.mom.base.source.controller;

import java.io.IOException;
import java.util.List;

import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.common.pojo.Restful;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "资源管理")
@RestController
@RequestMapping("resource")
@RequiredArgsConstructor
public class ResourceController {

	private final ResourceService resourceService;

	@Operation(summary = "根据id查询资源详情")
	@GetMapping("find/{id}")
	public Restful findAll(@PathVariable("id") String id) {
		return resourceService.find(id);
	}

    @Operation(summary = "查询资源的概要信息")
    @GetMapping("/find-summary/{id}")
    public Restful<Resource> findSummary(@PathVariable("id") String id) {
        return resourceService.findById(id);
    }
	
	@GetMapping("/find")
	public Restful<?> find(ComponentLimitDto limitDto) {
		return resourceService.find(limitDto);
	}

	@Operation(summary = "根据ID查询所有子节点")
	@GetMapping("find-children/{id}")
	public Restful findChildren(@PathVariable("id") String id, @RequestParam(value = "skip", required = false) List<String> skip) {
		return resourceService.findChildren(id, skip);
	}

//	@Security
	@Operation(summary = "删除资源")
	@DeleteMapping("delete/{id}")
	public Restful delete(@PathVariable("id") String id) {
		return resourceService.delete(id);
	}

//	@Security
	@Operation(summary = "批量删除资源")
	@DeleteMapping("delete-list")
	public Restful<?> deleteList(@RequestBody List<String> list) {
		list.forEach(resourceService::delete);
		return Restful.builder().msg("删除成功").build();
	}

	@Operation(summary = "下载")
	@GetMapping("download/{id}")
	public ResponseEntity download(@PathVariable("id") String id) {
		Restful<DownloadVo> fileRestful = resourceService.zipHpk(id);
		if (fileRestful.getCode() == Restful.CODE_ERROR) {
			return ResponseEntity.status(500).body(fileRestful.getMsg());
		}
		DownloadVo downloadVo = fileRestful.getData();
		// 创建文件资源
		FileSystemResource resource = new FileSystemResource(downloadVo.getFile());
		// 设置响应头
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + downloadVo.getFileName());
		headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
		try {
			return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResponseEntity.status(500).body("内部错误,下载失败");
	}

	@Operation(summary = "下载")
	@GetMapping("download-by-type")
	public ResponseEntity downloadByType(@RequestParam("type") String type) {
		Restful<DownloadVo> fileRestful = resourceService.zipHpkByType(type);
		if (fileRestful.getCode() == Restful.CODE_ERROR) {
			return ResponseEntity.status(500).body(fileRestful.getMsg());
		}
		DownloadVo downloadVo = fileRestful.getData();
		// 创建文件资源
		FileSystemResource resource = new FileSystemResource(downloadVo.getFile());
		// 设置响应头
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + downloadVo.getFileName());
		headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
		try {
			return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResponseEntity.status(500).body("内部错误,下载失败");
	}

	@Operation(summary = "启用/禁用该资源")
	@PostMapping("/enable")
	public Restful<?> enable(@RequestParam("id") String id, @RequestParam("enable") String enable) {
		return resourceService.enable(id, enable);
	}

	@Operation(summary = "查询某个资源的版本")
	@GetMapping("/find-ver")
	public Restful<?> findVersion(@RequestParam("id") String id) {
		return resourceService.findVersion(id);
	}

	@Operation(summary = "根据物质编码查询最新的资源")
	@GetMapping("/find-latest-by-code")
	public Restful<Resource> findLatestByCode(@RequestParam("code") String code) {
		return resourceService.findLatestByCode(code);
	}

    @Operation(summary = "根据资源名称匹配相似的资源")
    @GetMapping("/find-like")
    public Restful<List<RecommendVo>> findLike(@RequestParam("name") String name, @RequestParam("type") String typeCode) {
        return resourceService.findLike(name, typeCode);
    }

    @Operation(summary = "获取资源元数据")
	@GetMapping("/get-meta/{id}")
    public Restful<?> getMeta(@PathVariable("id") String id) {
    	return resourceService.getMeta(id);
    }
	
}
