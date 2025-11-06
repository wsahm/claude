package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.service.ReconTemplateService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "重构候选模板管理")
@Slf4j
@RestController
@RequestMapping("recon-template")
@RequiredArgsConstructor
public class ReconTemplateController {

	public final ReconTemplateService templateService;

	@Operation(summary = "查询所有重构候选模板")
	@GetMapping("list")
	public Restful list() {
		return templateService.findAll();
	}

	@Operation(summary = "分页查询所有的重构候选模板")
	@GetMapping("find")
	public Restful findAll(ResourceLimitDto resourceLimitDto) {
		return templateService.findAll(resourceLimitDto);
	}

	@Operation(summary = "通过id查询某一重构候选模板的详细信息")
	@GetMapping("find-details/{id}")
	public Restful<SceneUnitDetailsVo> findById(@PathVariable("id") String id) {
		return templateService.findById(id);
	}

	@Operation(summary = "编辑某一重构候选模板信息(重构候选模板名字和描述)")
	@PutMapping("/edit")
	public Restful<?> editSceneUnit(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description") String description) {
		return templateService.editSceneUnit(id, name, description);
	}

	@Operation(summary = "点击左侧树时，只展示当前节点下的数据")
	@GetMapping("find-by-tree")
	public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
		return templateService.findByTree(resourceLimitDto);
	}

	@Operation(summary = "查询所有重构候选模板详情")
	@GetMapping("find-all")
	public Restful<List<SceneMetadata>> findAllDetails() {
		return templateService.findAllDetails();
	}

	@Operation(summary = "重构候选模板分类树")
	@GetMapping("/tree")
	public Restful<?> tree(TreeQueryParams params) {
		return templateService.tree(params);
	}

    @Operation(summary = "获取重构候选模板下的外部服务构件")
    @GetMapping("/get-external-service-component")
    public Restful<?> getExternalServiceComponent(@RequestParam("id") String id) {
        return templateService.getExternalServiceComponent(id);
    }

    @Operation(summary = "获取重构候选模板下的通用构件")
    @GetMapping("/get-common-component")
    public Restful<?> getCommonComponent(@RequestParam("id") String id) {
        return templateService.getCommonComponent(id);
    }

    @Operation(summary = "导出重构候选模板数据")
    @GetMapping("/export")
    public ResponseEntity export() {
        File file = templateService.export();
        // 创建文件资源
        Resource resource = new FileSystemResource(file);
        String filename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }

}
