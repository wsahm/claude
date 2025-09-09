package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.service.NavigationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "导航管理")
@RestController
@RequestMapping("/navigation")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class NavigationController {
    @Resource
    NavigationService navigationService;
    @Operation(summary = "获取导航树")
    @GetMapping("/get")
    public Restful getNavigation(){
        List<Node> navigation = navigationService.getNavigation("1");
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("code","projectcode");
        result.put("name","项目1");
        result.put("attachments",null);
        result.put("children",navigation);
        return Restful.builder().data(result).build();
    }
}
