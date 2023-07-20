package com.sunsheen.mom.version.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.controller.BaseController;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.service.BranchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 
 * @author zhegnfan
 * @Date 2023年7月7日
 * @Type BranchController
 */
@Tag(name = "分支管理")
@RestController
@RequestMapping("branch")
public class BranchController extends BaseController {


    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @Operation(summary = "创建分支")
    
    @PostMapping("create")
    public Restful create(String account, @Parameter(allowEmptyValue = true,name = "localBranch") @RequestParam String localBranch, String branchName, String repository) {
        return branchService.createRemoteBranch(account, localBranch, branchName, repository);
    }

    @Operation(summary = "删除分支")
    @PostMapping("delete")
    public Restful delete(String account, String branchName, String repository) {
        return branchService.deleteRemoteBranch(account, branchName, repository);
    }

    @Operation(summary = "重命名分支")
    @PostMapping("rename")
    public Restful rename() {
        return toSuccess();
    }
    
    @Operation(summary = "查看分支列表")
    @GetMapping("all")
    public Restful all(String repository) {
        return branchService.getRemoteBranchList(repository);
    }
    
    @Operation(summary = "获取提交历史")
    @GetMapping("history")
    public Restful getCommitHistory(String account,String repository,String branch) {
        return branchService.getCommitHistory(account, repository, branch);
    }

}
