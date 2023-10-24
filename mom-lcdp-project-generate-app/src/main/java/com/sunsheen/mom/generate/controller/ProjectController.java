package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectListDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectController
 */
@Tag(name = "项目管理")
@RestController
@RequestMapping("project")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "读取工程列表")
    @GetMapping("list")
    public Restful list(ProjectListDto projectListDto) {
        return projectService.list(projectListDto);
    }

    @Operation(summary = "创建项目")
    @PostMapping("create")
    public Restful create(@RequestBody ProjectCreateDto projectCreateDto) {
        return projectService.create(projectCreateDto);
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("delete/{projectName}")
    public Restful delete(@PathVariable("projectName") String projectName) {
        return projectService.delete(projectName);
    }

    @Operation(summary = "保存工程文件")
    @PostMapping("operate")
    public Restful save(ProjectOperateDto projectOperateDto) {
        return projectService.save(projectOperateDto);
    }

    @Operation(summary = "读取文件内容")
    @GetMapping("read")
    public Restful readFile(@RequestParam("projectName") String projectName,
                            @RequestParam("fullName") String fullName) {
        return projectService.readFile(projectName, fullName);
    }

    @Operation(summary = "读取指定目录下的文件列表")
    @GetMapping("file/list")
    public Restful fileList(@RequestParam String projectName, @RequestParam String id) {
        return projectService.fileList(projectName, id);
    }

    @Operation(summary = "打开工程视图")
    @GetMapping("view")
    public Restful view(@RequestParam String projectName, @RequestParam String type) {
        return projectService.view(projectName, type);
    }

    @Operation(summary = "下载hkp文件")
    @GetMapping("/{filename:.+\\.hpk}")
    public ResponseEntity downHpk(@PathVariable String filename) {
        Restful<Path> pathRestful = projectService.zipHpk(filename);
        if (pathRestful.getCode() == Restful.CODE_ERROR) {
            return ResponseEntity.ok().body(pathRestful.getMsg());
        }
        // 创建文件资源
        Resource resource = new FileSystemResource(pathRestful.getData().toFile());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(resource.contentLength())
                    .body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }
}
