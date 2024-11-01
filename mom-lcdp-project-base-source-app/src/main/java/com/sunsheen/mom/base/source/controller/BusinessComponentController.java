package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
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
	public Restful<ComponentTreeVo> tree() {
		return businessComponentService.tree();
	}

	@Operation(summary = "分页查询业务构件")
	@GetMapping("find-page")
	public Restful<List<BusinessComponent>> findPage(ComponentLimitDto limitDto) {
		return businessComponentService.findAll(limitDto);
	}

	@Operation(summary = "下载业务构件")
	@GetMapping("download/{id}")
	public ResponseEntity<?> download(@PathVariable("id") String id) {
		Restful<DownloadVo> fileRestful = businessComponentService.zipHpk(id);
		if (fileRestful.getCode() == Restful.CODE_ERROR) {
			return ResponseEntity.status(500).body(fileRestful.getMsg());
		}
		DownloadVo downloadVo = fileRestful.getData();
		// 创建文件资源
		Resource resource = new FileSystemResource(downloadVo.getFile());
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

	@Operation(summary = "删除业务构件")
	@DeleteMapping("/delete")
	public Restful<?> deleteComponent(@RequestParam("id") String id) {
		return businessComponentService.delete(id);
	}

	@Operation(summary = "更新业务构件")
	@PutMapping("/edit")
	public Restful<?> updateComponent(BusinessComponent businessComponent) {
		return businessComponentService.update(businessComponent);
	}

	@Operation(summary = "根据id查询业务构件")
	@GetMapping("/find-detail/{id}")
	public Restful<BusinessComponent> findById(@PathVariable("id") String id) {
		return businessComponentService.find(id);
	}



}
