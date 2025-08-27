package com.sunsheen.mom.generate.controller.project.enterprise;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryViewDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.pojo.vo.TjViewVo;
import com.sunsheen.mom.generate.service.EnterpriseViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author ws
 */
@CheckHealth
@Tag(name = "企业运营管控视图管理")
@RestController
@RequestMapping("enterprise-view")
public class EnterpriseViewController {
    @Resource
    private EnterpriseViewService enterpriseViewService;
    @Operation(summary = "获取企业运营管控视图内容")
    @GetMapping("get")
    public Restful<TjViewVo> get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return enterpriseViewService.get(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "新建企业运营管控视图", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建企业运营管控视图")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        // 默认直接在根目录
        addDto.setParentCode(Constants.ENTERPRISE_CODE);
        return enterpriseViewService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存企业运营管控视图", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存企业运营管控视图")
    @PostMapping("save")
    public Restful save(@RequestBody FactoryViewDto saveDto) {
        return enterpriseViewService.save(saveDto);
    }

    @ValidatorLock
    @Log(msg = "删除企业运营管控视图", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除企业运营管控视图")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return enterpriseViewService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "企业运营管控视图重命名", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "企业运营管控视图重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody RenameDto renameDto) {
        return enterpriseViewService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
    }
}
