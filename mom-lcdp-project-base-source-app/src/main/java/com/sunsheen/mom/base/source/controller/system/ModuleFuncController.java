package com.sunsheen.mom.base.source.controller.system;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.ModuleFunc;
import com.sunsheen.mom.base.source.service.impl.system.ModuleFuncService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/moduleFunc")
public class ModuleFuncController {

    @Autowired
    private ModuleFuncService moduleFuncService;

    @UserLoginToken
    @GetMapping("/getModuleFunc")
    public Result getModuleFuncByModId(@RequestParam("modId") String modId) {
        return moduleFuncService.getModuleFuncByModId(modId);
    }

    @UserLoginToken
    @GetMapping("/isFuncCodeExist")
    public Result isFuncCodeExist(@RequestParam("funcCode") String funcCode) {
        return moduleFuncService.isFuncCodeExist(funcCode);
    }

    @UserLoginToken
    @PostMapping("/addModuleFunc")
    public Result addModuleFunc(@RequestBody ModuleFunc moduleFunc) {
        return moduleFuncService.addModuleFunc(moduleFunc);
    }

    @UserLoginToken
    @DeleteMapping("/deleteModuleFunc")
    public Result deleteModuleFuncById(@RequestBody List<String> idList) {
        return moduleFuncService.deleteModuleFuncById(idList);
    }

    @UserLoginToken
    @PutMapping("/updateModuleFunc")
    public Result updateModuleFunc(@RequestBody ModuleFunc moduleFunc) {
        return moduleFuncService.updateModuleFunc(moduleFunc);
    }

    @UserLoginToken
    @GetMapping("/getModuleFuncByRoleId")
    public Result getModuleFuncByRoleId(@RequestParam("roleId") String roleId) {
        return moduleFuncService.getModuleFuncByRoleId(roleId);
    }

    @UserLoginToken
    @PostMapping("/findByCondition")
    public Result findByCondition(@RequestBody Map<String, Object> paramMap) {
        return moduleFuncService.findByCondition(paramMap);
    }
}
