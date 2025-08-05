package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.service.PageComponentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "页面组件管理")
@RestController
@RequestMapping("page-component")
@CheckHealth
public class PageComponentController {

    private final PageComponentService pageComponentService;

    public PageComponentController(PageComponentService pageComponentService) {
        this.pageComponentService = pageComponentService;
    }

    @ValidatorLock
    @Operation(summary = "上传页面业务组件")
    @PostMapping(value = "upload")
    public Restful upload(@RequestBody PageComponentDto pageComponentDto) {
        return pageComponentService.upload(pageComponentDto);
    }

    @Operation(summary = "业务组件清单")
    @GetMapping("find")
    public Restful find() {
        return pageComponentService.find();
    }

    @Operation(summary = "下载业务组件")
    @GetMapping("download/{id}")
    public Restful download(@PathVariable("id") String id, @RequestParam("projectName") String projectName,
                            @RequestParam("pageCode") String pageCode, @RequestParam Map<String, Object> replaceParams) {
        return pageComponentService.download(projectName, pageCode, id, replaceParams);
    }
}
