package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.PageConditionDto;
import com.sunsheen.mom.generate.pojo.dto.PageObjectLibDto;
import com.sunsheen.mom.generate.service.BaseSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "基础资源库")
@RestController
@RequestMapping("/base-source")
@CheckHealth
public class BaseSourceController {

    private final BaseSourceService baseSourceService;

    public BaseSourceController(BaseSourceService baseSourceService) {
        this.baseSourceService = baseSourceService;
    }

    @Operation(summary = "业务组件清单")
    @GetMapping("component")
    public Restful component() {
        return baseSourceService.component();
    }

    @Operation(summary = "获取基础资源信息")
    @GetMapping("domain/tree")
    public Restful treeFromDomain(@RequestParam(value = "condition", required = false) String condition,
                                  @RequestParam(value = "fromScene", required = false) String fromScene,
                                  @RequestParam(value = "domainType", required = false) String domainType,
                                  @RequestParam(value = "isAll", required = false) boolean isAll) {
        return baseSourceService.treeFromDomain(condition, fromScene, domainType);
    }
    
    @Operation(summary = "获取场景细腻信息")
    @GetMapping("scene/tree")
    public Restful treeFromScene(@RequestParam(value = "condition", required = false) String condition,
                                  @RequestParam(value = "typeCode", required = false) String typeCode,
                                  @RequestParam(value = "fromScene", required = false) boolean fromScene) {
        return baseSourceService.treeFromScene(condition, typeCode, fromScene);
    }
    

    @Operation(summary = "获取对象库数据")
    @GetMapping("object")
    public Restful objectLib(PageObjectLibDto pageObjectLibDto) {
        return baseSourceService.objectLib(pageObjectLibDto);
    }

    @Operation(summary = "获取数据对象")
    @GetMapping("docu")
    public Restful docu(@RequestParam("id") String id) {
        return baseSourceService.docu(id);
    }

    @Operation(summary = "获取服务库")
    @GetMapping("service")
    public Restful service(PageConditionDto pageConditionDto) {
        return baseSourceService.service(pageConditionDto);
    }

    @Operation(summary = "上传MAVEN坐标")
    @PutMapping("maven")
    public Restful maven(@RequestBody MavenDto mavenDto) {
        return baseSourceService.maven(mavenDto);
    }

    @Operation(summary = "获取坐标信息")
    @GetMapping("maven")
    public Restful getMaven() {
        return baseSourceService.getMaven();
    }
}
