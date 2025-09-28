package com.sunsheen.mom.design.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.GenerateDocService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文档生成控制器
 */
@RestController
@RequestMapping("/generate")
@Tag(name = "文档生成接口", description = "提供项目相关文档生成功能")
public class GenerateDocController {

    @Resource
    private GenerateDocService generateDocService;

    @GetMapping("/project-design")
    @Operation(summary = "生成项目设计文档", description = "根据项目ID生成项目设计文档")
    public JSONObject generateProjectDesignDoc(
            @Parameter(description = "项目ID，必填")
            @RequestParam(name = "projectId", required = true) String projectId,
            @Parameter(description = "文档保存路径，必填")
            @RequestParam(name = "targetPath", required = true) String targetPath) {

        JSONObject result = new JSONObject();
        try {
            String filePath = generateDocService.generateProjectDesignDoc(projectId, targetPath);
            result.put("success", true);
            result.put("code", 200);
            result.put("message", "文档生成成功");
            result.put("data", new JSONObject().put("filePath", filePath));
        } catch (Exception e) {
            result.put("success", false);
            result.put("code", 500);
            result.put("message", "文档生成失败: " + e.getMessage());
            result.put("data", null);
        }
        return result;
    }
}