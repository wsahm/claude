package com.sunsheen.mom.base.source.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.service.ServiceFontComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "资源管理")
@RestController
@RequestMapping("serviceFont-component")
@RequiredArgsConstructor
public class ServiceFontComponentController {

    private final ServiceFontComponentService serviceFontComponentService;

    @Operation(summary = "查询服务装配构件树")
    @GetMapping("tree")
    public Restful<ComponentTreeVo> tree() {
        return serviceFontComponentService.tree();
    }

    @Operation(summary = "查询所有的服务装配构件")
    @GetMapping("find")
    public Restful findAll() {
        return serviceFontComponentService.findAll();
    }

    @Operation(summary = "查询树服务装配构件")
    @GetMapping("findTree")
    public String findTree() throws JsonProcessingException {
        return serviceFontComponentService.findTree();
    }
    @Operation(summary = "分页查询服务装配构件")
    @GetMapping("find-page")
    public Restful<List<PageComponentVo>> findPage(ComponentLimitDto limitDto) {
        return serviceFontComponentService.findAll(limitDto);
    }
    @Operation(summary = "下载构件")
    @GetMapping("download/{id}")
    public ResponseEntity<?> download(@PathVariable("id") String id) {
        Restful<DownloadVo> fileRestful = serviceFontComponentService.download(id);
        if (fileRestful.getCode() == Restful.CODE_ERROR) {
            return ResponseEntity.status(500).body(fileRestful.getMsg());
        }
        DownloadVo downloadVo = fileRestful.getData();
        // 创建文件资源
        Resource resource = new FileSystemResource(downloadVo.getFile());
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + downloadVo.getFileName());
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body("内部错误,下载失败");
    }
    @Operation(summary = "删除服务装配构件")
    @DeleteMapping("/delete")
    public Restful<?> deleteComponent(@RequestBody Map<String, List<String>> request) {
        Restful<?> restful = null;
        for (String id : request.get("ids")) {
            restful = serviceFontComponentService.delete(id);
        }
        return restful;
    }
    @Operation(summary = "更新服务装配构件")
    @PutMapping("/edit")
    public Restful<?> updateComponent(ResourceVo resourceVo) {
        return serviceFontComponentService.update(resourceVo);
    }

    @Operation(summary = "根据id查询服务装配构件")
    @GetMapping("/find-detail/{id}")
    public Restful<ResourceVo> findById(@PathVariable("id") String id) {
        return serviceFontComponentService.find(id);
    }
}
