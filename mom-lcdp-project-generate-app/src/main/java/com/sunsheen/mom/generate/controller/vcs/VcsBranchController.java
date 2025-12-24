package com.sunsheen.mom.generate.controller.vcs;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitDto;
import com.sunsheen.mom.generate.service.VcsBranchService;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "代码分支管理")
@RestController
@RequestMapping("vcs/branch")
@CheckHealth
public class VcsBranchController {
    @Resource
    private VcsBranchService vcsBranchService;

    @Operation(summary = "获取项目的全部分支")
    @GetMapping("/get-all-branch")
    public Restful<List<BranchListDto>> getAllBranch(@RequestParam("projectName") String projectName,
                                                     @RequestParam("type") Integer type) {
        return vcsBranchService.getAllBranch(projectName, type);
    }

    @Operation(summary = "提交")
    @PostMapping("/commit")
    public Restful<String> commit(@RequestBody CommitDto dto) throws JsonProcessingException {
        vcsBranchService.commit(dto);
        return Restful.ok("提交成功");
    }
}
