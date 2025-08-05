package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.service.BusinessComponentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "业务构件管理")
@RestController
@RequestMapping("business-component")
@RequiredArgsConstructor
public class BusinessComponentController {
    private final BusinessComponentService businessComponentService;

    @ValidatorLock
    @Operation(summary = "上传业务组件")
    @PostMapping(value = "upload")
    public Restful upload(@RequestBody BusinessComponentDto dto) {
        return businessComponentService.upload(dto);
    }

    @Operation(summary = "业务组件清单")
    @GetMapping("find")
    public Restful find() {
        return businessComponentService.find();
    }

    @ValidatorLock
    @Operation(summary = "下载业务组件")
    @GetMapping("download/{id}")
    public Restful download(@PathVariable("id") String id, @RequestParam("projectName") String projectName,
                            @RequestParam("pageCode") String pageCode, @RequestParam Map<String, Object> replaceParams) {
        return businessComponentService.download(projectName, pageCode, id, replaceParams);
    }

    @ValidatorLock
    @Operation(summary = "下载自动表单查询组件")
    @GetMapping("download-query-form/{id}")
    public Restful downloadQueryForm(@PathVariable("id") String id, @RequestParam("projectName") String projectName,
                            @RequestParam("parentCode") String parentCode, @RequestParam Map<String, Object> replaceParams) {
        return businessComponentService.download(projectName, parentCode, id, replaceParams);
    }
}
