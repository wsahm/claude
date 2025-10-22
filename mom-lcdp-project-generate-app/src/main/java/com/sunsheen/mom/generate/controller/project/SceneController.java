package com.sunsheen.mom.generate.controller.project;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.project.DownloadUnitDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.service.SceneService;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "场景管理")
@RestController
@RequestMapping("scene")
@CheckHealth
public class SceneController {


    private final SceneService sceneService;

    public SceneController(SceneService sceneService) {
        this.sceneService = sceneService;
    }

    @Operation(summary = "获取工程下所有场景")
    @GetMapping("all")
    public Restful getAll(@RequestParam("projectName") String projectName) {
        return sceneService.getAll(projectName);
    }

    @Operation(summary = "获取场景内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneService.get(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "新建场景", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建场景")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return sceneService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存场景", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存场景")
    @PostMapping("save")
    public Restful save(@RequestBody SceneDto sceneDto) {
        return sceneService.save(sceneDto);
    }

    @ValidatorLock
    @Log(msg = "删除场景", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除场景")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "重命名场景", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "场景重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody SceneDto sceneDto) {
        return sceneService.rename(sceneDto.getProjectName(), sceneDto.getCode(), sceneDto.getName());
    }


    @Log(msg = "导出场景", type = OperateLogTypeEnums.DOWNLOAD, codeFieldName = "codes")
    @Operation(summary = "导出场景")
    @GetMapping("/{filename:.+\\.hpk}")
    public ResponseEntity downHpk(@PathVariable("filename") String filename, @RequestParam("codes") String codes) {
        if (CharSequenceUtil.isEmpty(codes)) {
            return ResponseEntity.ok().body(Restful.builder().code(Restful.CODE_ERROR).msg("参数不能为空"));
        }
        String[] codeArray = codes.split(",");
        Restful<File> restful = sceneService.zipHpk(filename, Arrays.asList(codeArray));
        // 创建文件资源
        Resource resource = new FileSystemResource(restful.getData());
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

    @Log(msg = "导入场景", type = OperateLogTypeEnums.UPLOAD, codeFieldName = "parentCode")
    @Operation(summary = "导入场景")
    @PostMapping("/import/{projectName}/{parentCode}")
    public Restful<?> importHpk(@PathVariable("projectName") String projectName,
                                @PathVariable("parentCode")String parentCode,
                                @RequestParam("file") MultipartFile file) {
        return sceneService.importHpk(file, projectName, parentCode);
    }

    @Log(msg = "将选中的场景保存到基础资源库中", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
    @Operation(summary = "将选中的场景保存到基础资源库中")
    @GetMapping("/save-to-base-source")
    public Restful<?> saveToBaseSource(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneService.saveToBaseSource(projectName, code);
    }

    @Log(msg = "下载资源库中的场景", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE, codeFieldName = "parentCode")
    @Operation(summary = "下载资源库中的场景")
    @GetMapping("/download-from-base")
    public Restful<?> downloadFromBase(@RequestParam("projectName") String projectName,
                                           @RequestParam("sceneId") String sceneId,
                                           @RequestParam("parentCode") String parentCode) {
        return sceneService.downloadFromBase(projectName, sceneId, parentCode);
    }
    
}
