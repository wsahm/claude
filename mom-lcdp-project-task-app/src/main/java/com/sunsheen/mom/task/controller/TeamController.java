package com.sunsheen.mom.task.controller;

import com.sunsheen.mom.task.service.TeamService;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/team")
public class TeamController {
    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/getProjectMembers")
    public Result getProjectMembers(@RequestParam("projectId") String projectId, @RequestParam("page") Integer page,
                                    @RequestParam("limit") Integer limit) {
        return teamService.getProjectMembers(projectId, page, limit);
    }

    @GetMapping("/getUserList")
    public Result getUserList(@RequestParam("page") Integer page, @RequestParam("limit") Integer limit) {
        return teamService.getUserList(page, limit);
    }

    @GetMapping("/getUserByAccount")
    public Result getUserByAccount(@RequestParam("account") String account) {
        return teamService.getUserByAccount(account);
    }

    @GetMapping("/getRoleList")
    public Result getRoleList(@RequestParam("page") Integer page, @RequestParam("limit") Integer limit) {
        return teamService.getRoleList(page, limit);
    }

    @GetMapping("/getPermissionGroupList")
    public Result getPermissionGroupList(@RequestParam("page") Integer page, @RequestParam("limit") Integer limit) {
        return teamService.getPermissionGroupList(page, limit);
    }

    @PostMapping("/addProjectMembers")
    public Result addProjectMembers(@RequestBody Map<String, Object> paramMap) {
        return teamService.addProjectMembers(paramMap);
    }

    @DeleteMapping("/deleteProjectMemberById")
    public Result deleteProjectMemberById(@RequestParam("id") String id) {
        return teamService.deleteProjectMemberById(id);
    }
}
