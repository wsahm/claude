package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.PageService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page")
public class PageController {
    @Resource
    private PageService pageService;

    @Operation(summary = "获取页面详情")
    @GetMapping("/info/{id}")
    public Restful<PageResourceVo> findById(@PathVariable("id") String id) {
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
}
