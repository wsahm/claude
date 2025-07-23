package com.sunsheen.mom.base.source.controller.mrc;

import com.sunsheen.mom.base.source.service.FactoryService;
import com.sunsheen.mom.base.source.service.MrcSceneLineService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: MrcSceneLineController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("scene_line")
@RequiredArgsConstructor
public class MrcSceneLineController {

    public final MrcSceneLineService mrcSceneLineService;

    @Operation(summary = "查询所有的场景连线图")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return mrcSceneLineService.findAll(resourceLimitDto);
    }
}
