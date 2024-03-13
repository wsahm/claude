package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController("health")
public class HealthController {

    @GetMapping("/")
    public Result health() {
        return Result.builder().code(200).msg("健康检查成功!").data("ok").build();
    }

}
