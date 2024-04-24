package com.sunsheen.mom.generate.controller.project;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;
import com.sunsheen.mom.generate.service.PageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page")
@CheckHealth
public class PageController {

    private final PageService pageService;

    public PageController(PageService pageService) {
        this.pageService = pageService;
    }

    @Operation(summary = "获取页面内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageService.get(projectName, code);
    }

    @Log(type = FileTypeEnums.PAGE, operation = LogOperationEnums.ADD)
    @Operation(summary = "新建页面")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return pageService.create(addDto);
    }
    
    @Log(type = FileTypeEnums.PAGE, operation = LogOperationEnums.UPDATE)
    @Operation(summary = "保存页面")
    @PostMapping("save")
    public Restful save(@RequestBody PageDto pageDto) {
        return pageService.save(pageDto);
    }

    @Log(type = FileTypeEnums.PAGE, operation = LogOperationEnums.DEL)
    @Operation(summary = "删除页面")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageService.delete(projectName, code);
    }

    @Operation(summary = "复制页面")
    @PostMapping("copy")
    public Restful copy(@RequestBody PageDto pageDto) {
        return pageService.copy(pageDto);
    }

    @Log(type = FileTypeEnums.PAGE, operation = LogOperationEnums.RENAME)
    @Operation(summary = "页面重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody PageDto pageDto) {
        return pageService.rename(pageDto.getProjectName(), pageDto.getCode(), pageDto.getName());
    }

    @Operation(summary = "读取system下页面")
    @GetMapping("/system/get")
    public Restful getSystem(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageService.getSystem(projectName, code);
    }

    @Log(type = FileTypeEnums.PAGE, operation = LogOperationEnums.UPDATE)
    @Operation(summary = "保存系统页面")
    @PostMapping("/system/save")
    public Restful saveSystem(@RequestBody PageDto pageDto) {
        return pageService.saveSystem(pageDto);
    }


}
