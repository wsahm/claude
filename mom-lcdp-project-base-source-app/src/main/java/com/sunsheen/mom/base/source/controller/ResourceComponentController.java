package com.sunsheen.mom.base.source.controller;

import com.alibaba.excel.EasyExcel;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.service.ResourceComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("resource-component")
public class ResourceComponentController {
    @Resource
    private ResourceComponentService resourceComponentService;
    
    @Operation(summary = "导入指标Excel文件，回填构件描述")
    @PostMapping("import-mom-component-excel")
    public Restful<?> importMOMComponentExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Restful.error("上传的文件不能为空");
        }

        try {
            // 读取指定sheet的数据
            List<MomResourceComponentExcelDTO> excelDataList = EasyExcel.read(file.getInputStream())
                    .head(MomResourceComponentExcelDTO.class)
                    .sheet("指标4.1.1-200个(改名)")
                    .doReadSync();

            // 处理数据更新
            return resourceComponentService.updateComponentDescriptions(excelDataList);
        } catch (IOException e) {
            return Restful.error("读取Excel文件失败: " + e.getMessage());
        } catch (Exception e) {
            return Restful.error("导入失败: " + e.getMessage());
        }
    }

    @Operation(summary = "导出业务构件使用说明")
    @GetMapping("export-component-report")
    public ResponseEntity exportComponentReport() {
        Restful<File> restful = resourceComponentService.exportComponentReport();
        return exportFile(restful.getData());
    }

    @Operation(summary = "按照excel中对应的构件信息导出业务构件使用说明")
    @PostMapping("export-component-report-by-excel")
    public ResponseEntity exportComponentReportByExcel(@RequestParam("file") MultipartFile file) throws IOException {
        Restful<File> restful = resourceComponentService.exportComponentReportByExcel(file);
        return exportFile(restful.getData());
    }
    
    private ResponseEntity exportFile(File file) {
        // 创建文件资源
        org.springframework.core.io.Resource resource = new FileSystemResource(file);
        String filename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }

    @Operation(summary = "打包下载所有资源")
    @GetMapping("download-resource-zip")
    public ResponseEntity downloadResourceZip() {
        return exportFile(resourceComponentService.downloadAllResourcesAsZip());
    }
}