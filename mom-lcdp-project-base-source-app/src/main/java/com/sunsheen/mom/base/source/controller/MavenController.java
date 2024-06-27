package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.entity.Maven;
import com.sunsheen.mom.base.source.service.MavenService;
import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/maven")
public class MavenController {

    @Autowired
    private MavenService mavenService;

    /**
     * 添加maven坐标
     *
     * @return
     */
    @PostMapping("add")
    public Restful add(@RequestBody Maven mavenDto) {
        return mavenService.add(mavenDto);
    }

    /**
     * 获取所有构件
     *
     * @return
     */
    @GetMapping("all")
    public Restful findAll() {
        return mavenService.findAll();
    }

    /**
     * 修改Maven坐标信息
     *
     * @param maven
     * @return
     */
    @PutMapping("modify")
    public Restful modify(@RequestBody Maven maven) {
        return mavenService.modify(maven);
    }


    @DeleteMapping("deleteMaven")
    public Restful deleteMaven(@RequestBody String[] ids) {
        return mavenService.deleteById(ids);
    }
}
