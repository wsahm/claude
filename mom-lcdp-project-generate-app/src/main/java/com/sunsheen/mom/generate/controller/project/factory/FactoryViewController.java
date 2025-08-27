package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryViewDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.pojo.vo.TjViewVo;
import com.sunsheen.mom.generate.service.FactoryViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author ws
 */
@CheckHealth
@Tag(name = "工厂视图管理")
@RestController
@RequestMapping("factory-view")
public class FactoryViewController {
    @Resource
    private FactoryViewService factoryViewService;
    @Operation(summary = "获取工厂视图内容")
    @GetMapping("get")
    public Restful<TjViewVo> get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryViewService.get(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "新建工厂视图", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建工厂视图")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return factoryViewService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存工厂视图", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存工厂视图")
    @PostMapping("save")
    public Restful save(@RequestBody FactoryViewDto saveDto) {
        return factoryViewService.save(saveDto);
    }

    @ValidatorLock
    @Log(msg = "删除工厂视图", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除工厂视图")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryViewService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "工厂视图重命名", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "工厂视图重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody RenameDto renameDto) {
        return factoryViewService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
    }
}
