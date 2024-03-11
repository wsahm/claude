package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.OmlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "关系信息")
@RestController
@RequestMapping("oml")
@CheckHealth
public class OmlController {

    private final OmlService omlService;

    public OmlController(OmlService omlService) {
        this.omlService = omlService;
    }

    @Operation(summary = "获取父级物质编码")
    @GetMapping("belong")
    public Restful belong(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return omlService.belong(projectName, code);
    }

    @Operation(summary = "获取顶级场景下的所有页面")
    @GetMapping("page/all")
    public Restful belong(@RequestParam("projectName") String projectName) {
        return omlService.pageAll(projectName);
    }
}
