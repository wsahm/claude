package com.sunsheen.mom.design.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.service.GenerateDocService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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
    @Log(value = "生成项目设计文档")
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


    /**
     * 生成文件，返回给前端文件
     * @param projectId 项目id
     * @param response 返回对象
     */
    @GetMapping("/project-design_download_file")
    @Operation(summary = "生成项目设计文档", description = "根据项目ID生成项目设计文档")
    @Log(value = "生成项目设计文档")
    public void generateProjectDesignDocDownloadFile(@Parameter(description = "项目ID，必填")
                                  @RequestParam(name = "projectId") String projectId,
                                  HttpServletResponse response) {
        try {
            // 调用服务生成文档对象
            XWPFDocument document = generateDocService.generateProjectDesignDocForDownload(projectId);

            // 查询项目信息


            // 设置响应头
            String fileName = URLEncoder.encode("项目设计文档.docx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            // 写入响应流
            try (ServletOutputStream out = response.getOutputStream()) {
                document.write(out);
                out.flush();
            }
        } catch (Exception e) {
            throw new RuntimeException("下载失败: " + e.getMessage(), e);
        }
    }

}