package com.sunsheen.mom.generate.client.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.client.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("system")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    @GetMapping("info")
    public Restful getInfo() {
        return systemService.getInfo();
    }

}
