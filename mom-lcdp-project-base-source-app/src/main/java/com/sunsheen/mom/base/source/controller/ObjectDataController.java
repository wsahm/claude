package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ObjectDataLimitDto;
import com.sunsheen.mom.base.source.service.ObjectDataService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "对象数据管理")
@RestController
@RequestMapping("object-data")
@RequiredArgsConstructor
public class ObjectDataController {

    private final ObjectDataService objectDataService;

    @Operation(summary = "查询所有的场景")
    @GetMapping("find")
    public Restful find(ObjectDataLimitDto objectDataLimitDto) {
        return objectDataService.find(objectDataLimitDto);
    }
}
