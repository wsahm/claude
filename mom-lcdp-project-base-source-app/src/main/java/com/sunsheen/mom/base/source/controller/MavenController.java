package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.MavenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("maven")
public class MavenController {

    @Autowired
    private MavenService mavenService;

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
