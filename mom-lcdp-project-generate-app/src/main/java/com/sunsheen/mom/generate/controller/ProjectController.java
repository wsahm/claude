package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectListDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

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
    @GetMapping("project/list")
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

    @Operation(summary = "文件操作")
    @PostMapping("operate")
    public Restful operate(@RequestBody ProjectOperateDto projectOperateDto) {
        return projectService.operate(projectOperateDto);
    }

    @Operation(summary = "读取文件内容")
    @GetMapping("read")
    public Restful readFile(@RequestParam("projectName") String projectName,
                            @RequestParam("fullName") String fullName) {
        return projectService.readFile(projectName, fullName);
    }

    @Operation(summary = "工程文件列表,folderName四个选项,1:biz,2:java,3.react,4.具体的工程名")
    @GetMapping("file/list")
    public Restful listFile(@RequestParam("projectName") String projectName,
                            @RequestParam("folderName") String folderName) {
        return projectService.reactFileList(projectName, folderName);
    }

    @Operation(summary = "清理工程")
    @PostMapping("clear")
    public Restful clear(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return projectService.clear(projectName, projectType);
    }

    @Operation(summary = "编译工程")
    @PostMapping("build")
    public Restful build(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return projectService.build(projectName, projectType);
    }

    @Operation(summary = "打包工程")
    @PostMapping("package")
    public Restful mvnPackage(@RequestParam("projectName") String projectName,
                              @RequestParam("projectType") String projectType) {
        return projectService.mvnPackage(projectName, projectType);
    }

    @Operation(summary = "打包结果下载,暂未实现")
    @PostMapping("package/down")
    public Restful packageDown(@RequestParam("projectName") String projectName) {
        return projectService.packageDown(projectName);
    }


}
