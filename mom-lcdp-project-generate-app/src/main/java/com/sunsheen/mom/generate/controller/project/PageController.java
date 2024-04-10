package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageSaveDto;
import com.sunsheen.mom.generate.service.PageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "新建页面")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return pageService.create(addDto);
    }

    @Operation(summary = "保存页面")
    @PostMapping("save")
    public Restful save(@RequestBody PageSaveDto pageSaveDto) {
        return pageService.save(pageSaveDto);
    }

    @Operation(summary = "删除页面")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageService.delete(projectName, code);
    }

    @Operation(summary = "读取system下页面")
    @GetMapping("/system/get")
    public Restful getSystem(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageService.getSystem(projectName, code);
    }

    @Operation(summary = "保存系统页面")
    @PostMapping("/system/save")
    public Restful saveSystem(@RequestBody PageSaveDto pageSaveDto) {
        return pageService.saveSystem(pageSaveDto);
    }

    @Operation(summary = "上传页面组件")
    @PostMapping(value = "component", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Restful pageComponent(@RequestBody PageComponentDto pageComponentDto) {
        return pageService.pageComponent(pageComponentDto);
    }
}
