package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.DataModelService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "数据模型管理")
@RestController
@RequestMapping("data-model")
public class DataModelController {
    @Resource
    private DataModelService dataModelService;

    @GetMapping("/list")
    public Restful list() {
        return dataModelService.list();
    }
}
