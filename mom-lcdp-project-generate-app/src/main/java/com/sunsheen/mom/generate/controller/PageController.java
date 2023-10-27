package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneCreateDto;
import com.sunsheen.mom.generate.service.PageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page")
public class PageController {

    private final PageService pageService;

    public PageController(PageService pageService) {
        this.pageService = pageService;
    }

    @Operation(summary = "获取页面内容")
    @GetMapping("get")
    public Restful get(@RequestParam String projectName, @RequestParam String sceneId) {
        return null;
    }

    @Operation(summary = "新建页面")
    @PostMapping("create")
    public Restful create(@RequestBody SceneCreateDto sceneCreateDto) {
        return null;
    }

}
