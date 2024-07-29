package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.download.FileTaskDto;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.common.pojo.Restful;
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

import java.io.IOException;

@Tag(name = "资源管理")
@Slf4j
@RestController
@RequestMapping("scene-unit")
@RequiredArgsConstructor
public class SceneUnitController {

    public final SceneUnitService sceneUnitService;

    @Operation(summary = "查询所有的场景单元")
    @GetMapping("find")
    private Restful findAll(ResourceLimitDto resourceLimitDto) {
        return sceneUnitService.findAll(resourceLimitDto);
    }

    @Operation(summary = "通过id查询某一场景单元的详细信息")
    @GetMapping("find-details/{id}")
    private Restful<SceneUnitDetailsVo> findById(@PathVariable("id") String id) {
        return sceneUnitService.findById(id);
    }

    @Operation(summary = "编辑某一场景单元信息(场景单元名字和描述)")
    @PutMapping("/edit")
    private Restful<?> editSceneUnit(@RequestParam("id") String id, @RequestParam("name") String name, @RequestParam("description")String description) {
        return sceneUnitService.editSceneUnit(id, name, description);
    }

    @Operation(summary = "下载")
    @GetMapping("download/{id}")
    public ResponseEntity<?> download(@PathVariable("id") String id) {
        Restful<FileTaskDto> restful = sceneUnitService.zipHpk(id);
        if (null == restful.getData()) {
            return ResponseEntity.status(500).body(null);
        }
        // 创建文件资源
        Resource resource = new FileSystemResource(restful.getData().getFile());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + restful.getData().getFilename());
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        } finally {
            FileClearTask.path.push(restful.getData().getPath());
        }
        return ResponseEntity.status(500).body(null);
    }
}
