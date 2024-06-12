package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.service.NpmService;
import com.sunsheen.mom.base.source.service.impl.MavenService;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.NpmDto;
import com.sunsheen.mom.common.pojo.entity.Npm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/npm")
public class NpmController {

    @Autowired
    private NpmService npmService;

    /**
     * 添加npm坐标
     *
     * @return
     */
    @PostMapping("add")
    public Result add(@RequestBody NpmDto npmDto) {
        return npmService.add(npmDto);
    }

    /**
     * 获取所有构件
     *
     * @return
     */
    @GetMapping("all")
    public Result findAll() {
        return npmService.findAll();
    }

    /**
     * 修改npm坐标信息
     *
     * @param npm
     * @return
     */
    @PutMapping("modify")
    public Result modify(@RequestBody Npm npm){
        return npmService.modify(npm);
    }

    @DeleteMapping("deleteNpm")
    public  Result deleteById(@RequestBody String[] ids){
        return npmService.deleteById(ids);
    }
}
