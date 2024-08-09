package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.PageComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "资源管理")
@RestController
@RequestMapping("page-component")
@RequiredArgsConstructor
public class PageComponentController {

    public final PageComponentService pageComponentService;

    @Operation(summary = "查询所有的页面组合构件")
    @GetMapping("find")
    private Restful findAll() {
        return pageComponentService.findAll();
    }

    @Operation(summary = "分页查询页面构件")
    @GetMapping("find-page")
    private Restful<List<PageComponentVo>> findPage(BaseLimitDto limitDto) {
        return pageComponentService.findAll(limitDto);
    }

}
