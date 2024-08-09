package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.DomainService;
import com.sunsheen.mom.base.source.service.HomeService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @Operation(summary = "首页-资源统计")
    @GetMapping("count")
    public Restful count() {
        return homeService.count();
    }


    @Operation(summary = "首页-热门资源统计")
    @GetMapping("hot-count")
    public Restful hotResourceCount(@RequestParam(value = "top", required = false, defaultValue = "5") int top) {
        return homeService.hotResourceCount(top);
    }

    @Operation(summary = "查询物质编码含义")
    @GetMapping("code-detail")
    public Restful<String> getCodeDetail(@RequestParam("code") String code) {
        return homeService.getCodeDetail(code);
    }
}
