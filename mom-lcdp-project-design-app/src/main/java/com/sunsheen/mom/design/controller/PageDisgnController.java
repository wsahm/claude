package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.PageDesignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "页面设计管理")
@RestController
@RequestMapping("/pageDesign")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class PageDisgnController {

    @Resource
    PageDesignService pageDesignService;

    @Operation(summary = "获取推荐列表")
    @PostMapping("/recommand/list")
    public Restful recommandList(){
        return pageDesignService.getRecommandList();
    }
}
