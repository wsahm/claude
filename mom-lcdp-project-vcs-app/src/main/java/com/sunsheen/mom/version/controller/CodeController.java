package com.sunsheen.mom.version.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.controller.BaseController;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.service.CodeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeController
 * @descrip 后续account会从token中获取
 */
@Tag(name = "代码管理")
@RestController
@RequestMapping("code")
public class CodeController extends BaseController {

    private CodeService codeService;

    public CodeController(CodeService codeService) {
        this.codeService = codeService;
    }

    @Operation(summary = "拉取代码")
    @PostMapping("pull")
    public Restful pull(String projectPath, String repositoryName) {
        
        return codeService.pull(projectPath, repositoryName);
    }

    @Operation(summary = "克隆代码")
    @PostMapping("clone")
    public Restful clone(String projectPath, String repositoryName, boolean isForce) {
        return codeService.clone(projectPath, repositoryName, isForce);
    }

    @Operation(summary = "推送代码")
    @PostMapping("push")
    public Restful push(String projectPath, String repositoryName, String commitMsg) {
        return codeService.push(projectPath, repositoryName, commitMsg);
    }
    
    @Operation(summary = "查看冲突详情")
    @GetMapping("conflict/detail")
    public Restful getConfilict(String projectPath, String repositoryName) {
    	return codeService.getConfilict(projectPath, repositoryName);
    }
}
