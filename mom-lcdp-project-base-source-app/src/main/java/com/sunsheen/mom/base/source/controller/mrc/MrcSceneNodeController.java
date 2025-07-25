package com.sunsheen.mom.base.source.controller.mrc;

import com.sunsheen.mom.base.source.service.FactoryService;
import com.sunsheen.mom.base.source.service.MrcSceneNodeService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: MrcSceneNodeController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/17 17:45
 * @Version 1.0
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("scene_node")
@RequiredArgsConstructor
public class MrcSceneNodeController {

    public final MrcSceneNodeService mrcSceneNodeService;

    @Operation(summary = "查询所有的工厂")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return mrcSceneNodeService.findAll(resourceLimitDto);
    }
}
