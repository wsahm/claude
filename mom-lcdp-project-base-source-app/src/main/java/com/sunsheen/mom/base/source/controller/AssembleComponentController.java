package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.AssembleComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "服务组件管理")
@RestController
@RequestMapping("/assemble")
@RequiredArgsConstructor
public class AssembleComponentController {
    private final AssembleComponentService assembleComponentService;

    @GetMapping("/find-all")
    public Restful<?> findAll() {
        return assembleComponentService.findAll();
    }
}
