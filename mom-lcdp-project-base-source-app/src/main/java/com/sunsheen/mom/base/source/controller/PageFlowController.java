package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.PageFlowService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "页面逻辑流")
@RestController
@RequestMapping("page-flow")
@RequiredArgsConstructor
public class PageFlowController {


    public final PageFlowService pageFlowService;

    @Operation(summary = "查询所有的页面逻辑流")
    @GetMapping("find")
    private Restful findAll() {
        return pageFlowService.findAll();
    }
}
