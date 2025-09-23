package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.recommend.DownloadResourceDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.service.RecommendProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Tag(name = "项目推荐")
@RestController
@RequestMapping("recommend-project")
public class RecommendProjectController {
    @Resource
    private RecommendProjectService recommendProjectService;
    @Operation(summary = "推荐项目，并获取其中的场景单元树")
    @PostMapping("/recommend")
    public Restful<List<TreeViewDto>> recommend(@RequestParam("file") MultipartFile file) {
        List<TreeViewDto> result= recommendProjectService.recommend(file);
        return Restful.okWithData(result);
    }

    @Operation(summary = "下载指定项目中的指定场景单元资源")
    @PostMapping("/download")
    public ResponseEntity download(@RequestBody List<DownloadResourceDto> params) {
        File file = recommendProjectService.download(params);
        FileSystemResource resource = new FileSystemResource(file);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body("内部错误,下载失败");
    }
}
