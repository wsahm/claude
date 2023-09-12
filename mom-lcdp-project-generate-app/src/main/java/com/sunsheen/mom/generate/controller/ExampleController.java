package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.service.ExampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "示例工程")
@RestController
@RequestMapping("/example")
public class ExampleController {

    private final ExampleService exampleService;

    public ExampleController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @Operation(summary = "获取示例工程")
    @GetMapping("project")
    public Restful getExample(HttpServletRequest request, @RequestParam String folderName) {
        return exampleService.getExample(request.getRemoteAddr(), folderName);
    }

    @Operation(summary = "项目还原")
    @PostMapping("reset")
    public Restful reset(HttpServletRequest request, @RequestParam(required = false) String fullPath) {
        return exampleService.reset(request.getRemoteAddr(), fullPath);
    }


    @Operation(summary = "读取文件")
    @GetMapping("file")
    public Restful readFile(HttpServletRequest request, @RequestParam String fullName) {
        return exampleService.readFile(request.getRemoteAddr(), fullName);
    }

    @Operation(summary = "文件的增删改")
    @PostMapping("save")
    public Restful save(HttpServletRequest request, ProjectOperateDto projectOperateDto) {
        return exampleService.save(request.getRemoteAddr(), projectOperateDto);
    }

}
