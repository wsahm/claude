package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.impl.MavenService;

import com.sunsheen.mom.common.pojo.entity.Maven;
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

    /**
     * 修改Maven坐标信息
     *
     * @param maven
     * @return
     */
    @PutMapping("modify")
    public Result modify(@RequestBody Maven maven){
        return mavenService.modify(maven);
    }
    @DeleteMapping("deleteMaven")
    public Result deleteMaven(@RequestBody String[] ids){
//        for (String id : ids) {
//            System.err.println(id);
//        }
//        System.err.println(ids.toString());
        return mavenService.deleteById(ids);
    }
}
