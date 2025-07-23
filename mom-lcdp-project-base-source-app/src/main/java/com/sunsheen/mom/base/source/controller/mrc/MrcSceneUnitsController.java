package com.sunsheen.mom.base.source.controller.mrc;

import com.sunsheen.mom.base.source.service.MrcSceneNodeService;
import com.sunsheen.mom.base.source.service.MrcSceneUnitsService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: MrcSceneUnitsController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("scene_units")
@RequiredArgsConstructor
public class MrcSceneUnitsController {

    public final MrcSceneUnitsService mrcSceneUnitsService;

    @Operation(summary = "查询所有的工厂")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return mrcSceneUnitsService.findAll(resourceLimitDto);
    }
}
