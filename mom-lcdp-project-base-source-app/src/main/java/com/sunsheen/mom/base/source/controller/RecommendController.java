package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ResourceKeywordDto;
import com.sunsheen.mom.base.source.pojo.entity.ResourceKeyword;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "推荐构件")
@RestController
@RequestMapping("recommend")
public class RecommendController {
    @Resource
    private RecommendService recommendService;

    @Operation(summary = "推荐构件")
    @GetMapping("/find")
    public Restful<?> find(@RequestParam("type") String type, @RequestParam("keyword") String keyword) {
        return Restful.okWithData(recommendService.find(type, keyword));
    }

    @Operation(summary = "新增或修改构件关键字")
    @PostMapping("/save")
    public Restful<?> save(@RequestBody ResourceKeywordDto resourceKeyword) {
        recommendService.save(resourceKeyword);
        return Restful.ok("新增成功");
    }

    @Operation(summary = "根据构件id删除构件关键字")
    @DeleteMapping("/delete-by-resource-id")
    public Restful<?> deleteByResourceId(@RequestParam("resourceId") String resourceId) {
        recommendService.deleteByResourceId(resourceId);
        return Restful.ok("删除成功");
    }

}
