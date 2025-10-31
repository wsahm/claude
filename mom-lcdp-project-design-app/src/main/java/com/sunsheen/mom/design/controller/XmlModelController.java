package com.sunsheen.mom.design.controller;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;

import com.sunsheen.mom.design.service.XmlModelService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import java.io.IOException;

@Tag(name = "XML模型管理")
@RestController
@RequestMapping("/xml-model")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class XmlModelController {
    @Resource
    XmlModelService xmlModelService;
    @Operation(summary = "获取XML模型")
    @GetMapping("/generate")
    public String generateUmlModel(@Parameter(description = "当前节点的场景名称", required = true)
            @RequestParam("sceneId") String sceneId) throws XPathExpressionException, ParserConfigurationException, IOException, SAXException {

        return xmlModelService.generateUmlModel(sceneId);
    }
}