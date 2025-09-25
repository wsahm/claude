package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.service.HomePageService;
import com.sunsheen.mom.design.util.DrawioParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "设计平台首页")
@RestController
@RequestMapping("/platform-home-page")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class HomePageController {
    @Resource
    HomePageService homePageService;

    @Operation(summary = "获取功能模块图")
    @GetMapping("/initialize/{projectName}")
    public Restful getFunctionalModuleDiagram(@PathVariable("projectName")String projectName){
        return homePageService.initializeHomePage(projectName);
    }
}
