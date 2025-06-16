package com.sunsheen.mom.generate.controller.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.NavigationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "导航栏")
@RestController
@RequestMapping("/navigation")
public class NavigationController {
    @Resource
    private NavigationService navigationService;

    @GetMapping
    public Restful<?> list(@RequestParam("type") String type) {
        return navigationService.list(type);
    }
}
