package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.vo.TjViewVo;
import com.sunsheen.mom.design.service.FactoryViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author ws
 */
@Tag(name = "工厂视图管理")
@RestController
@RequestMapping("factory-view")
public class FactoryViewController {
    @Resource
    private FactoryViewService factoryViewService;
    @Operation(summary = "获取工厂视图内容")
    @GetMapping("get")
    public Restful<TjViewVo> get(@RequestParam("id") String id) {
        return factoryViewService.get(id);
    }

    @Log("新建工厂视图")
    @Operation(summary = "新建工厂视图")
    @PostMapping("create")
    public Restful create(@RequestParam("parentId") String parentId, @RequestParam("name") String name) {
        return factoryViewService.create(parentId, name);
    }

    @Log("删除工厂视图")
    @Operation(summary = "删除工厂视图")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("id") String id) {
        return factoryViewService.delete(id);
    }

    @Log("工厂视图重命名")
    @Operation(summary = "工厂视图重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestParam("id") String id, @RequestParam("name") String name) {
        return factoryViewService.rename(id, name);
    }

    @Operation(summary = "通过 operationControlViewId 获取工厂视图内容")
    @GetMapping("/get/view/{operationControlViewId}")
    public Restful<TjViewVo> getView(@PathVariable("operationControlViewId") String operationControlViewId) {
        return factoryViewService.findByFactoryId(operationControlViewId);
    }
}
