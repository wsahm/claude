package com.sunsheen.mom.design.controller;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;

import com.sunsheen.mom.design.service.XmlModelService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "XML模型管理")
@RestController
@RequestMapping("/api/xml-model")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class XmlModelController {
    @Resource
    XmlModelService xmlModelService;
    @Operation(summary = "获取XML模型")
    @GetMapping("/generate")
    public String generateUmlModel() {
        return xmlModelService.generateUmlModel();
    }
}