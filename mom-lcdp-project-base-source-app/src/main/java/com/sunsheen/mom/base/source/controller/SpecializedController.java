package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.service.SpecializedService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: SpecializedController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("specialized")
@RequiredArgsConstructor
public class SpecializedController {

    public final SpecializedService specializedService;

    @Operation(summary = "查询所有的专业")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return specializedService.findAll(resourceLimitDto);
    }

    @Operation(summary = "通过id查询某一专业的详细信息")
    @GetMapping("find-details/{id}")
    public Restful<SceneDetailsVo> findById(@PathVariable("id") String id) {
        return specializedService.findById(id);
    }
}
