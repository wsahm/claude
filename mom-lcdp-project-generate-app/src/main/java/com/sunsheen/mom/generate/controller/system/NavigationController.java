package com.sunsheen.mom.generate.controller.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.NavigationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "导航栏")
@RestController
@RequestMapping("/navigation")
public class NavigationController {
    @Resource
    private NavigationService navigationService;
    @Operation(summary = "获取导航栏")
    @GetMapping
    public Restful<?> list() {
        return navigationService.list();
    }

    @Operation(summary = "临时导航栏")
    @GetMapping("/get-temporary")
    public Restful<?> getTemporary() {
        return navigationService.getTemporary();
    }

    @Operation(summary = "保存临时导航栏")
    @PostMapping("/save-temporary")
    public Restful<?> saveTemporary(@RequestBody Object data) {
        return navigationService.saveTemporary(data);
    }
}
