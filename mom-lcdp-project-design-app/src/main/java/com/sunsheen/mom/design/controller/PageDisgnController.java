package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;
import com.sunsheen.mom.design.service.PageDesignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Tag(name = "页面设计管理")
@RestController
@RequestMapping("/pageDesign")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class PageDisgnController {
    @Resource
    PageDesignService pageDesignService;

    @Operation(summary = "获取推荐列表")
    @GetMapping("/recommand/list")
    public Restful recommandList(@RequestParam("projectId")String projectId,@RequestParam("name")String name,@RequestParam("type")String type){
        return pageDesignService.getRecommandList(projectId,name,type);
    }

    @Operation(summary = "获取选定文件")
    @PostMapping("/recommand/get")
    public Restful getFileContent(@RequestBody RecommendRequest recommendRequest) throws IOException {
        return pageDesignService.getContent(recommendRequest);
    }

    @Operation(summary = "获取视图")
    @GetMapping("/view/get/{useCaseDiagramId}")
    public Restful getView(@PathVariable("useCaseDiagramId") String useCaseDiagramId){
        return Restful.builder().data(pageDesignService.getView(useCaseDiagramId)).build();
    }

    @Operation(summary = "保存视图")
    @PostMapping("/view/save")
    @Log(value = "保存视图")
    public Restful saveView(@RequestBody PageDesignView pageDesignView){
        return pageDesignService.saveView(pageDesignView);
    }

    @Operation(summary = "获取页面逻辑")
    @GetMapping("/pl/get/{itemId}")
    public Restful getPL(@PathVariable("itemId") String itemId){
        return pageDesignService.getPL(itemId);
    }

    @Operation(summary = "保存页面逻辑")
    @PostMapping("/pl/save")
    @Log(value = "保存页面逻辑")
    public Restful savePL(@RequestBody PageDesignPL pageDesignPL){
        return pageDesignService.savePL(pageDesignPL);
    }

    @Operation(summary = "获取业务逻辑")
    @GetMapping("/sa/get/{itemId}")
    public Restful getSA(@PathVariable("itemId") String itemId){
        return pageDesignService.getSA(itemId);
    }

    @Operation(summary = "保存业务逻辑")
    @PostMapping("/sa/save")
    @Log(value = "保存业务逻辑")
    public Restful saveSA(@RequestBody PageDesignSA pageDesignSA){
        return pageDesignService.saveSA(pageDesignSA);
    }
    
    @Operation(summary = "创建并下载文件压缩包")
    @GetMapping("/download/{projectId}")
    @Log(value = "导出设计成果物")
    public ResponseEntity<byte[]> downloadFiles(@PathVariable("projectId") String projectId) {
        try {
            byte[] zipData = pageDesignService.createAndZipFiles(projectId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "design-files.zip");
            
            return new ResponseEntity<>(zipData, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}