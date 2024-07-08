/**
 *
 */
package com.sunsheen.mom.generate.controller.project.log;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.log.LogDto;
import com.sunsheen.mom.generate.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
@Tag(name = "日志管理")
@RequestMapping("/log")
@RestController
public class LogController {
    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @Operation(summary = "获取日志信息")
    @GetMapping("/business/{projectName}")
    public Restful log(@PathVariable("projectName") String projectName, LogDto logDto) {
        return logService.list(projectName, logDto.getPageNum(), logDto.getPageSize());
    }

    @Operation(summary = "获取系统日志")
    @GetMapping("/system")
    public Restful systemLog() {
        return logService.systemLog();
    }

    @Operation(summary = "读取系统日志")
    @GetMapping("/system/read")
    public Restful readLog(LogDto logDto) {
        return logService.readLog(logDto.getFileName(), logDto.getPageNum(), logDto.getPageSize());
    }

    @Operation(summary = "下载系统日志")
    @GetMapping("/system/download/{fileName}")
    public ResponseEntity download(@PathVariable("fileName") String fileName) {
        if (StrUtil.isEmpty(fileName)) {
            return ResponseEntity.status(500).body("参数不全,下载失败!");
        }
        Restful<File> fileRestful = logService.download(fileName);
        Resource resource = new FileSystemResource(fileRestful.getData());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);

    }


}
