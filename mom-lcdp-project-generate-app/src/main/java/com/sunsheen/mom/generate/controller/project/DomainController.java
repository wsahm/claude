//package com.sunsheen.mom.generate.controller.project;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;
//import com.sunsheen.mom.generate.service.DomainService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.web.bind.annotation.*;
//
//@Tag(name = "域管理")
//@RestController
//@RequestMapping("domain")
//@CheckHealth
//public class DomainController {
//
//    private final DomainService domainService;
//
//    public DomainController(DomainService domainService) {
//        this.domainService = domainService;
//    }
//
//    @Operation(summary = "创建域/子域")
//    @PostMapping("create")
//    public Restful create(DomainCreateDto dto) {
//        return domainService.create(dto);
//    }
//
//    @Operation(summary = "获取域信息")
//    @GetMapping("get")
//    public Restful get(@RequestParam("projectName") String projectName) {
//        return domainService.get(projectName);
//    }
//}
