package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.entity.Npm;
import com.sunsheen.mom.base.source.service.NpmService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("npm")
public class NpmController {

    @Autowired
    private NpmService npmService;

    /**
     * 添加npm坐标
     *
     * @return
     */
    @PostMapping("add")
    public Restful add(@RequestBody Npm npmDto) {
        return npmService.add(npmDto);
    }

    /**
     * 获取所有构件
     *
     * @return
     */
    @GetMapping("all")
    public Restful findAll() {
        return npmService.findAll();
    }

    @GetMapping("find")
    public Restful<List<Npm>> findAll(BaseLimitDto limitDto) {
        return npmService.findAll(limitDto);
    }

    /**
     * 修改npm坐标信息
     *
     * @param npm
     * @return
     */
    @PutMapping("modify")
    public Restful modify(@RequestBody Npm npm) {
        return npmService.modify(npm);
    }

    @DeleteMapping("deleteNpm")
    public Restful deleteById(@RequestBody String[] ids) {
        return npmService.deleteById(ids);
    }
}
