package com.sunsheen.mom.generate.controller.project.specialized;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.service.SpecializedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wensong
 */
@Tag(name = "专业管理")
@RestController
@RequestMapping("/specialized")
public class SpecializedController {
    @Resource
    private SpecializedService specializedService;

    @ValidatorLock
    @Log(msg = "新建专业", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建专业")
    @PostMapping("create")
    public Restful<?> create(@RequestBody AddDto addDto) {
        return specializedService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "重命名专业", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "专业重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody RenameDto renameDto) {
        return specializedService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
    }
}
