package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ProjectReferenceRecordLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.service.ProjectReferenceRecordService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "项目引用构件管理")
@RestController
@RequestMapping("/project-reference-record")
public class ProjectReferenceRecordController {
    @Resource
    private ProjectReferenceRecordService projectReferenceRecordService;

    @Operation(summary = "插入项目引用构件")
    @PostMapping("/insert")
    public Restful<?> insert(@RequestBody ProjectReferenceRecordDto record) {
        return projectReferenceRecordService.insert(record);
    }

    @Operation(summary = "查询项目引用构件")
    @GetMapping("/find/{resourceId}")
    public Restful<?> find(@PathVariable("resourceId") String resourceId) {
        return projectReferenceRecordService.find(resourceId);
    }

    @Operation(summary = "删除项目引用构件")
    @DeleteMapping("/delete")
    public Restful<?> delete(@RequestParam("code") String code,
                             @RequestParam("projectName") String projectName) {
        return projectReferenceRecordService.delete(projectName, code);
    }
    @Operation(summary = "删除项目引用构件")
    @DeleteMapping("/delete-by-codes")
    public Restful<?> deleteByCodes(@RequestParam("codes") List<String> codes,
                             @RequestParam("projectName") String projectName) {
        return projectReferenceRecordService.delete(projectName, codes);
    }
}
