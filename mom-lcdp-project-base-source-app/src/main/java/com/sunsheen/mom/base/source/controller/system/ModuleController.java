package com.sunsheen.mom.base.source.controller.system;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Module;
import com.sunsheen.mom.base.source.service.impl.system.ModuleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/module")
public class ModuleController {
    @Autowired
    private ModuleService moduleService;

    @UserLoginToken
    @GetMapping("/getModuleFuncAll")
    public Result getModuleFuncAll() {
        return moduleService.getModuleFuncAll();
    }

    @UserLoginToken
    @GetMapping("/isModCodeExist")
    public Result isModCodeExist(@RequestParam("modCode") String modCode) {
        return moduleService.isModCodeExist(modCode);
    }

    @UserLoginToken
    @PostMapping("/addModule")
    public Result addModule(@RequestBody Module module) {
        return moduleService.addModule(module);
    }

    @UserLoginToken
    @PutMapping("/uploadModImg")
    public Result uploadModImg(@RequestParam("id") String id, @RequestParam("modImg") MultipartFile modImg) {
        return moduleService.uploadModImg(id, modImg);
    }

    @UserLoginToken
    @DeleteMapping("/deleteModule")
    public Result deleteModuleById(@RequestBody List<String> idList) {
        return moduleService.deleteModuleById(idList);
    }

    @UserLoginToken
    @PutMapping("/updateModule")
    public Result updateModule(@RequestBody Module module) {
        return moduleService.updateModule(module);
    }

    @UserLoginToken
    @GetMapping("/getModuleFuncByRoleId")
    public Result getModuleFuncByRoleId(@RequestParam("roleId") String roleId) {
        return moduleService.getModuleFuncByRoleId(roleId);
    }

    @UserLoginToken
    @PostMapping("/findByCondition")
    public Result findByCondition(@RequestBody Map<String, Object> paramMap) {
        return moduleService.findByCondition(paramMap);
    }
}
