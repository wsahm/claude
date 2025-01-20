package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.service.ServiceFontComponentService;
import com.sunsheen.mom.common.pojo.Restful;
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
@RequestMapping("serviceFont-component")
@RequiredArgsConstructor
public class ServiceFontComponentController {

    private final ServiceFontComponentService serviceFontComponentService;

    @Operation(summary = "查询服务装配构件树")
    @GetMapping("tree")
    public Restful<ComponentTreeVo> tree() {
        return serviceFontComponentService.tree();
    }

    @Operation(summary = "查询所有的服务装配构件")
    @GetMapping("find")
    public Restful findAll() {
        return serviceFontComponentService.findAll();
    }

    @Operation(summary = "分页查询服务装配构件")
    @GetMapping("find-page")
    public Restful<List<PageComponentVo>> findPage(ComponentLimitDto limitDto) {
        return serviceFontComponentService.findAll(limitDto);
    }
}
