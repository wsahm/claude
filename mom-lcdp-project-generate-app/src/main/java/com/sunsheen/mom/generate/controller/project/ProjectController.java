package com.sunsheen.mom.generate.controller.project;

import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.CheckProjectExist;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectController
 */
@Tag(name = "项目管理")
@RestController
@RequestMapping("project")
@CheckHealth
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "读取工程列表")
    @GetMapping("list")
    public Restful list(PageProjectDto pageProjectDto) {
        return projectService.list(pageProjectDto);
    }

    @GetMapping("find/{projectName}")
    public Restful findProjectByCode(@PathVariable("projectName") String projectName) {
        return projectService.findProjectByCode(projectName);
    }

    @CheckProjectExist(validated = false)
    @Operation(summary = "查看历史工程(版本管理仓库和服务器仓库)")
    @GetMapping("history")
    public Restful history() {
        return projectService.history();
    }

    @CheckProjectExist(validated = false)
    @Operation(summary = "创建项目")
    @PostMapping("create")
    public Restful create(@RequestBody ProjectCreateDto projectCreateDto) {
        return projectService.create(projectCreateDto);
    }

    @Operation(summary = "修改项目")
    @PutMapping("update")
    public Restful update(@RequestBody BaseProjectMetadata baseProjectMetadata) {
        return projectService.update(baseProjectMetadata);
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("delete/{projectName}")
    public Restful delete(@PathVariable("projectName") String projectName) {
        return projectService.delete(projectName);
    }

    /**
     * @param projectName 工程名字
     * @param type        type 类型，可选值为 {@link ProjectConstants#TREE_VIEW}
     *                    {@link ProjectConstants#PLAN_VIEW}
     *                    {@link ProjectConstants#TILE_VIEW}
     *                    {@link ProjectConstants#BLOCK_VIEW}
     * @return
     */
    @Operation(summary = "打开工程")
    @GetMapping("view")
    public Restful view(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                        @RequestParam(name = "nodeCode", required = false) String nodeCode) {
        return projectService.view(projectName, type, nodeCode);
    }

    @Operation(summary = "下载hkp文件")
    @GetMapping("/{filename:.+\\.hpk}")
    public ResponseEntity downHpk(@PathVariable("filename") String filename, @RequestParam("codes") String codes) {
        if (CharSequenceUtil.isEmpty(codes)) {
            return ResponseEntity.ok().body(Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空"));
        }
        String[] codeArray = codes.split(",");
        Restful<File> restful = projectService.zipHpk(filename, Arrays.asList(codeArray));
        // 创建文件资源
        Resource resource = new FileSystemResource(restful.getData());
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

    @Operation(summary = "构建OMl")
    @PostMapping("build/{projectName}")
    public Restful build(@PathVariable("projectName") String prjectName) {
        return projectService.build(prjectName);
    }
}
