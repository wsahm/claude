package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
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
public class OmlInfoController {

    private final OmlService omlService;

    public OmlInfoController(OmlService omlService) {
        this.omlService = omlService;
    }

    @Operation(summary = "获取父级物质编码")
    @GetMapping("belong")
    public Restful belong(@RequestParam String projectName, @RequestParam String code) {
        return omlService.belong(projectName, code);
    }
}
