package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageFlowDto;
import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;
import com.sunsheen.mom.generate.service.PageFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "页面逻辑流管理")
@RestController
@RequestMapping("page-flow")
@CheckHealth
public class PageFlowController {

    private final PageFlowService pageFlowService;

    public PageFlowController(PageFlowService pageFlowService) {
        this.pageFlowService = pageFlowService;
    }

    @Operation(summary = "获取页面逻辑流内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageFlowService.get(projectName, code);
    }

    @Log(type = FileTypeEnums.PAGELOGIC, operation = LogOperationEnums.ADD)
    @Operation(summary = "新建页面逻辑流")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return pageFlowService.create(addDto);
    }

    @Log(type = FileTypeEnums.PAGELOGIC, operation = LogOperationEnums.UPDATE)
    @Operation(summary = "保存页面逻辑流")
    @PostMapping("save")
    public Restful save(@RequestBody PageFlowDto pageFlowDto) {
        return pageFlowService.save(pageFlowDto);
    }

    @Log(type = FileTypeEnums.PAGELOGIC, operation = LogOperationEnums.DEL)
    @Operation(summary = "删除页面逻辑流")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return pageFlowService.delete(projectName, code);
    }

    @Operation(summary = "复制页面逻辑流")
    @PostMapping("copy")
    public Restful copy(@RequestBody PageFlowDto pageFlowDto) {
        return pageFlowService.copy(pageFlowDto);
    }

    @Log(type = FileTypeEnums.PAGELOGIC, operation = LogOperationEnums.RENAME)
    @Operation(summary = "页面逻辑流重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody PageFlowDto pageFlowDto) {
        return pageFlowService.rename(pageFlowDto.getProjectName(), pageFlowDto.getCode(), pageFlowDto.getName());
    }
}
