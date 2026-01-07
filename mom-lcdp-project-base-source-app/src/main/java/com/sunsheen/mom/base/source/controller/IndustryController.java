package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.vo.IndustryTreeVo;
import com.sunsheen.mom.base.source.service.IndustryService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "行业管理")
@RestController
@RequestMapping("industry")
public class IndustryController {
    @Resource
    private IndustryService industryService;

    @Operation(summary = "根据父级id查询子行业")
    @GetMapping("/getByParentId")
    public Restful<List<Industry>> getByParentId(@RequestParam("parentId") String parentId) {
        return Restful.okWithData(industryService.getByParentId(parentId));
    }

    @Operation(summary = "获取行业树")
    @GetMapping("/tree")
    public Restful<List<IndustryTreeVo>> tree() {
        return Restful.okWithData(industryService.tree());
    }

    @Operation(summary = "获取行业树根据类型")
    @GetMapping("/treeByType")
    public Restful<List<IndustryTreeVo>> treeByType(@RequestParam("type") String type) {
        return Restful.okWithData(industryService.treeByType(type));
    }

    @Operation(summary = "获取全部行业")
    @GetMapping("/getAll")
    public Restful<List<Industry>> getAll() {
        return Restful.okWithData(industryService.getAll());
    }
}
