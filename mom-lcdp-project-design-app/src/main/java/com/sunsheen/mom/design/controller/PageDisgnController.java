package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.service.PageDesignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Tag(name = "页面设计管理")
@RestController
@RequestMapping("/pageDesign")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class PageDisgnController {

    @Resource
    PageDesignService pageDesignService;

    @Operation(summary = "获取推荐列表")
    @GetMapping("/recommand/list")
    public Restful recommandList(){
        return pageDesignService.getRecommandList();
    }

    @Operation(summary = "获取选定文件")
    @PostMapping("/recommand/get")
    public Restful getFileContent(@RequestBody RecommendRequest recommendRequest) throws IOException {
        return pageDesignService.getContent(recommendRequest);
    }
}
