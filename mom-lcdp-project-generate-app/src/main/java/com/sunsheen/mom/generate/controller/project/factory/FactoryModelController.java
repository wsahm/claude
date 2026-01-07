package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryModelMetadata;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.service.FactoryModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;

/**
 * @author ws
 */
@Tag(name = "工厂模型")
@RestController
@RequestMapping("/factory-model")
@CheckHealth
public class FactoryModelController {

	@Resource
	private FactoryModelService factoryModelService;

    @Operation(summary = "获取工厂模型信息")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryModelService.get(projectName, code);
    }
    @Operation(summary = "获取工厂模型内容")
    @GetMapping("get-content")
    public ResponseEntity<?> getContent(@RequestParam("projectName") String projectName, @RequestParam("code") String code) throws FileNotFoundException {
        File file = factoryModelService.getContentFile(projectName, code);
        // 2. 创建 InputStreamResource
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        // 3. 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
        headers.add(HttpHeaders.CONTENT_TYPE, "application/gzip");
        headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
        headers.add(HttpHeaders.PRAGMA, "no-cache");
        headers.add(HttpHeaders.EXPIRES, "0");
        // 4. 返回响应实体
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .body(resource);
    }

    @ValidatorLock
    @Log(msg = "新建工厂模型", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建工厂模型")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return factoryModelService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存工厂模型", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存工厂模型")
    @PostMapping("save")
    public Restful save(@RequestParam("projectName") String projectName,
                        @RequestParam("code") String code,
                        @RequestParam("file") MultipartFile file) throws IOException {
        FactoryModelDto saveDto = new FactoryModelDto(projectName, code);
        return factoryModelService.save(saveDto, file);
    }
    @ValidatorLock
    @Log(msg = "保存工厂模型基础参数", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存工厂模型基础参数")
    @PostMapping("/save-params")
    public Restful save(@RequestParam("projectName") String projectName,
                        @RequestParam("code") String code,
                        @RequestBody FactoryModelMetadata.Source source) throws IOException {
        FactoryModelDto saveDto = new FactoryModelDto(projectName, code, source.getCamera());
        return factoryModelService.save(saveDto);
    }
    @ValidatorLock
    @Log(msg = "保存工厂模型背景", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存工厂模型背景")
    @PostMapping("/save-params-back")
    public Restful save(@RequestParam("projectName") String projectName,
                        @RequestParam("code") String code,
                        @RequestBody Map<String, Object> params) throws IOException {
        FactoryModelDto saveDto = new FactoryModelDto(projectName, code);
        saveDto.setBack(params);
        return factoryModelService.save(saveDto);
    }

    @ValidatorLock
    @Log(msg = "删除工厂模型", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除工厂模型")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryModelService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "工厂模型重命名", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "工厂模型重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody RenameDto renameDto) {
        return factoryModelService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
    }

    @Operation(summary = "获取全部工厂模型信息")
    @GetMapping("list")
    public Restful list(@RequestParam("projectName") String projectName) {
        return factoryModelService.list(projectName);
    }

}



