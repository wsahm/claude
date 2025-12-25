package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.RecommendRequest;
import com.sunsheen.mom.design.pojo.entity.MtcTaskFile;
import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;
import com.sunsheen.mom.design.service.PageDesignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Map;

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
    @NotFilterXss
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
    @NotFilterXss
    public Restful savePL(@RequestBody PageDesignPL pageDesignPL){
        return pageDesignService.savePL(pageDesignPL);
    }

    @Operation(summary = "新建页面逻辑")
    @PostMapping("/pl/add")
    @Log(value = "新建页面逻辑")
    @NotFilterXss
    public Restful addPL(@RequestParam("name") String name,@RequestParam("useCaseDiagramId") String useCaseDiagramId){
        return pageDesignService.addPL(name,useCaseDiagramId);
    }

    @Operation(summary = "修改页面逻辑名称")
    @PostMapping("/pl/edit")
    @Log(value = "修改页面逻辑名称")
    public Restful editPLName(@RequestParam("id") String id,@RequestParam("newName") String newName){
        return pageDesignService.editPLName(id,newName);
    }

    @Operation(summary = "删除页面逻辑")
    @DeleteMapping("/pl/delete/{id}")
    @Log(value = "删除页面逻辑")
    public Restful deletePL(@PathVariable("id") String id){
        return pageDesignService.deletePL(id);
    }

    @Operation(summary = "获取业务逻辑")
    @GetMapping("/sa/get/{itemId}")
    public Restful getSA(@PathVariable("itemId") String itemId){
        return pageDesignService.getSA(itemId);
    }

    @Operation(summary = "保存业务逻辑")
    @PostMapping("/sa/save")
    @Log(value = "保存业务逻辑")
    @NotFilterXss
    public Restful saveSA(@RequestBody PageDesignSA pageDesignSA){
        return pageDesignService.saveSA(pageDesignSA);
    }

    @Operation(summary = "新建业务逻辑")
    @PostMapping("/sa/add")
    @Log(value = "新建业务逻辑")
    @NotFilterXss
    public Restful addSA(@RequestParam("name") String name,@RequestParam("useCaseDiagramId") String useCaseDiagramId){
        return pageDesignService.addSA(name,useCaseDiagramId);
    }

    @Operation(summary = "修改业务逻辑名称")
    @PostMapping("/sa/edit")
    @Log(value = "修改业务逻辑名称")
    public Restful editSAName(@RequestParam("id") String id,@RequestParam("newName") String newName){
        return pageDesignService.editSAName(id,newName);
    }

    @Operation(summary = "删除业务逻辑")
    @DeleteMapping("/sa/delete/{id}")
    @Log(value = "删除业务逻辑")
    public Restful deleteSA(@PathVariable("id") String id){
        return pageDesignService.deleteSA(id);
    }
    
    @Operation(summary = "创建并下载文件压缩包")
    @GetMapping("/download")
    @Log(value = "导出设计成果物")
    public ResponseEntity<byte[]> downloadFiles(@RequestParam("projectId")String projectId,@RequestParam("taskId")String taskId) {
        try {
            byte[] zipData = pageDesignService.createAndZipFiles(projectId,taskId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "design-files.zip");
            ResponseEntity<byte[]> responseEntity = new ResponseEntity<>(zipData, headers, HttpStatus.OK);
            return responseEntity;
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}