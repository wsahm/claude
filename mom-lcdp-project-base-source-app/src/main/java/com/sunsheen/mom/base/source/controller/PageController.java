package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.service.PageService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page")
public class PageController {
    @Resource
    private PageService pageService;

    @Operation(summary = "获取页面详情")
    @GetMapping("/find-details")
    public Restful<PageResourceVo> findById(@RequestParam("id") String id) {
        return pageService.findById(id);
    }

    @Operation(summary = "分页查找页面")
    @GetMapping("/find-page")
    public Restful<?> findPage(ResourceLimitDto resourceLimitDto) {
        return pageService.findAll(resourceLimitDto);
    }
    @Operation(summary = "获取全部页面")
    @GetMapping("/find")
    public Restful<?> find() {
        return pageService.findAll();
    }
    @Operation(summary = "查询页面树")
    @GetMapping("tree")
    public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
        return pageService.tree(params);
    }

    @Operation(summary = "编辑")
    @PutMapping("edit")
    public Restful<?> edit(@RequestParam("id") String id, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "description", required = false) String description) {
        return pageService.edit(id, name, description);
    }
}
