package com.sunsheen.mom.generate.controller.project.enterprise;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.project.enterprise.EnterpriseProjectSetDto;
import com.sunsheen.mom.generate.service.EnterpriseProjectSetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@CheckHealth
@Tag(name = "企业项目集管理")
@RestController
@RequestMapping("enterprise-project-set")
public class EnterpriseProjectSetController {

    private final EnterpriseProjectSetService enterpriseProjectSetService;

    public EnterpriseProjectSetController(EnterpriseProjectSetService enterpriseProjectSetService) {
        this.enterpriseProjectSetService = enterpriseProjectSetService;
    }

    @Operation(summary = "创建项目集")
    @PostMapping("create")
    public Restful create(@RequestBody EnterpriseProjectSetDto enterpriseProjectSetDto) {
        return enterpriseProjectSetService.create(enterpriseProjectSetDto);
    }

    @Operation(summary = "更新项目集")
    @PutMapping("update")
    public Restful update(@RequestBody EnterpriseProjectSetDto enterpriseProjectSetDto) {
        return enterpriseProjectSetService.update(enterpriseProjectSetDto);
    }

    @Operation(summary = "删除项目集")
    @DeleteMapping("delete/{id}")
    public Restful delete(@PathVariable("id") String id) {
        return enterpriseProjectSetService.delete(id);
    }

    @Operation(summary = "查询项目集详情")
    @GetMapping("detail/{id}")
    public Restful detail(@PathVariable("id") String id) {
        return enterpriseProjectSetService.detail(id);
    }

    @Operation(summary = "查询项目集列表")
    @GetMapping("list")
    public Restful list(@RequestParam(value = "parent", required = false) String parent) {
        return enterpriseProjectSetService.list(parent);
    }

    @Operation(summary = "查询所有项目集")
    @GetMapping("all")
    public Restful all() {
        return enterpriseProjectSetService.all();
    }

    @Operation(summary = "查询项目集树状结构")
    @GetMapping("tree")
    public Restful tree() {
        return enterpriseProjectSetService.tree();
    }
}