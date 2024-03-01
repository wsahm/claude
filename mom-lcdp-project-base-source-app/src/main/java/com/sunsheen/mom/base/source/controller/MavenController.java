package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.MavenDto;
import com.sunsheen.mom.base.source.service.MavenService;
import com.sunsheen.mom.base.source.utils.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("maven")
public class MavenController {

    private final MavenService mavenService;

    public MavenController(MavenService mavenService) {
        this.mavenService = mavenService;
    }

    /**
     * 添加maven坐标
     *
     * @return
     */
    @PutMapping("add")
    public Result add(@RequestBody MavenDto mavenDto) {
        return mavenService.add(mavenDto);
    }

    /**
     * 获取所有构件
     *
     * @return
     */
    @GetMapping("all")
    public Result findAll() {
        return mavenService.findAll();
    }
}
