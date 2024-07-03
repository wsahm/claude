package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.DomainService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("domain")
@RequiredArgsConstructor
public class DomainController {

    private final DomainService domainService;

    @Operation(summary = "统计各大域下的所有资源总数")
    @GetMapping("count-class")
    public Restful count(@RequestParam(value = "skip", required = false) List<String> skip) {
        return domainService.count(skip);
    }

    @Operation(summary = "以域为根节点,构造其下所有节点的树形结构")
    @GetMapping("tree")
    public Restful tree(@RequestParam(value = "skip", required = false) List<String> skip) {
        return domainService.tree(skip);
    }

}
