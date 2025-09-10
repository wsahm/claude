package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.VcsUrlDto;
import com.sunsheen.mom.generate.service.ProjectVcsService;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "项目VCS管理")
@RestController
@RequestMapping("/project-vcs")
public class ProjectVcsController {
    @Resource
    private ProjectVcsService projectVcsService;
    @Operation(summary = "获取项目当前分支")
    @GetMapping("/get-branch")
    public Restful<String> getBranch(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        return projectVcsService.getBranch(projectName, type);
    }

    @Operation(summary = "获取项目的全部分支")
    @GetMapping("/get-all-branch")
    public Restful<List<BranchListDto>> getAllBranch(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        return projectVcsService.getAllBranch(projectName, type);
    }

    @Operation(summary = "新建分支")
    @PostMapping("/create-branch")
    public Restful<String> createBranch(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                                        @RequestParam("branchName") String branchName) {
        projectVcsService.createBranch(projectName, type, branchName);
        return Restful.ok("新建分支成功");
    }

    @Operation(summary = "删除分支")
    @DeleteMapping("/delete-branch")
    public Restful<String> deleteBranch(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                                        @RequestParam("branchName") String branchName) {
        projectVcsService.deleteBranch(projectName, type, branchName);
        return Restful.ok("删除分支成功");
    }

    @Operation(summary = "推送")
    @GetMapping("/push")
    public Restful<String> push(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                                @RequestParam("commitMsg") String commitMsg) {
        projectVcsService.push(projectName, type, commitMsg);
        return Restful.ok("推送成功");
    }

    @Operation(summary = "拉取")
    @GetMapping("/pull")
    public Restful<String> pull(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        projectVcsService.pull(projectName, type);
        return Restful.ok("拉取成功");
    }
    @Operation(summary = "提交")
    @GetMapping("/commit")
    public Restful<String> commit(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                                  @RequestParam("commitMsg") String commitMsg) {
        projectVcsService.commit(projectName, type, commitMsg);
        return Restful.ok("提交成功");
    }

    @Operation(summary = "切换分支")
    @GetMapping("/switch-branch")
    public Restful<String> switchBranch(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
                                       @RequestParam("branchName") String branchName) {
        projectVcsService.switchBranch(projectName, type, branchName);
        return Restful.ok("切换分支成功");
    }

    @Operation(summary = "获取项目前后端仓库地址")
    @GetMapping("/get-vcs-url")
    public Restful<VcsUrlDto> getVcsUrl(@RequestParam("projectName") String projectName) {
        return projectVcsService.getVcsUrl(projectName);
    }

}
