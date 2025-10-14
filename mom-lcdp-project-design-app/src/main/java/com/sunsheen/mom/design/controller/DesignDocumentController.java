package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.annotation.Log;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;

/**
 * 设计文档-接口类
 */
@RestController
@RequestMapping("/DesignDocumentController")
public class DesignDocumentController {

    /**
     * 设计文档 - 下载 Word 模板 【已不用】
     *
     * @return Word 文件流
     */
    @GetMapping("/downloadWord")
    @Log(value = "下载 Word 模板")
    public ResponseEntity<byte[]> downloadWord() {
        try {
            // 使用 ClassPathResource 确保打包后也能读取
            Resource resource = new ClassPathResource("设计文档模版/设计文档-文档模板.docx");

            if (!resource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(("文件不存在: " + resource.getFilename()).getBytes());
            }

            // 读取文件内容为字节数组
            byte[] fileBytes;
            try (InputStream inputStream = resource.getInputStream()) {
                fileBytes = inputStream.readAllBytes();
            }

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            // 防止中文乱码，文件名需要转码
            String filename = java.net.URLEncoder.encode("设计文档.docx", "UTF-8");
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");

            return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("下载失败：" + e.getMessage()).getBytes());
        }
    }
}
