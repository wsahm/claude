package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.service.PageComponentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page-component")
@CheckHealth
public class PageComponentController {

    private final PageComponentService pageComponentService;

    public PageComponentController(PageComponentService pageComponentService) {
        this.pageComponentService = pageComponentService;
    }

    @Operation(summary = "上传页面业务组件")
    @PostMapping(value = "upload")
    public Restful upload(@RequestBody PageComponentDto pageComponentDto) {
        return pageComponentService.upload(pageComponentDto);
    }


    @Operation(summary = "业务组件清单")
    @GetMapping("get")
    public Restful get() {
        return pageComponentService.get();
    }
}
