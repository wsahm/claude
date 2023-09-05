package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.ExampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @Operation(summary = "读取文件")
    @GetMapping("file")
    public Restful readFile(HttpServletRequest request, @RequestParam String fullName) {
        return exampleService.readFile(request.getRemoteAddr(), fullName);
    }
}
