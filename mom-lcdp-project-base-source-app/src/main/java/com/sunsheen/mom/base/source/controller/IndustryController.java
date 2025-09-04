package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.vo.IndustryTreeVo;
import com.sunsheen.mom.base.source.service.IndustryService;
import com.sunsheen.mom.common.pojo.Restful;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("industry")
public class IndustryController {
    @Resource
    private IndustryService industryService;

    @GetMapping("/getByParentId")
    public Restful<List<Industry>> getByParentId(@RequestParam("parentId") String parentId) {
        return Restful.okWithData(industryService.getByParentId(parentId));
    }

    @GetMapping("/tree")
    public Restful<List<IndustryTreeVo>> tree() {
        return Restful.okWithData(industryService.tree());
    }
    @GetMapping("/treeByType")
    public Restful<List<IndustryTreeVo>> treeByType(@RequestParam("type") String type) {
        return Restful.okWithData(industryService.treeByType(type));
    }
}
