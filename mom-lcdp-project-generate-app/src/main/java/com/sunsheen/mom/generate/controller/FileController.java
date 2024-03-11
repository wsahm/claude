package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.FileServerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "文件管理服务")
@RestController
@RequestMapping("file")
@CheckHealth
public class FileController {
    private final Logger logger = LoggerFactory.getLogger(FileController.class);

    private FileServerService fileServerService;

    public FileController(FileServerService fileServerService) {
        this.fileServerService = fileServerService;
    }

    @Operation(summary = "图片上传接口,传入一个文件得到一个“filekey”用于下载")
    @PostMapping("/upload")
    public Restful upload(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> map = fileServerService.upload(file);
            if (map == null) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("上传文件为空").build();
            }
            return Restful.builder().msg("上传文件成功").data(map).build();
        } catch (Exception ex) {
            logger.error("上传文件出错", ex);
            return Restful.builder().code(Restful.CODE_ERROR).msg("上传文件出错").build();
        }
    }

    @Operation(summary = "根据fileKey获取文件url,通过上面的方法得到的filekey访问得到一个filerl，通过这个url下载(访问)文件")
    @GetMapping("/url/{fileKey}")
    public Restful getFileByFileKey(@PathVariable("fileKey") String fileKey) {
        Map<String, Object> map = fileServerService.getFileByFileKey(fileKey);
        if (map == null) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("fileKey为空").build();
        }
        if (!map.containsKey("timestamp")) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("fileKey不存在").build();
        }
        return Restful.builder().msg("获取文件Url成功").data(map).build();
    }

    @Operation(summary = "获取默认图标库")
    @GetMapping("/url/default")
    public Restful getDefaultFile() {

        return fileServerService.getDefaultFiles();
    }
}
