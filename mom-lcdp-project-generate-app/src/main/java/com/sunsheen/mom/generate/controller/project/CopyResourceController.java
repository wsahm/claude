package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.service.CopyResourceService;
import com.sunsheen.mom.generate.strategy.impl.copy.CopyPageStrategy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ws
 */
@Tag(name = "复制资源接口")
@RestController
@RequestMapping("/copy-resource")
public class CopyResourceController {
    @Resource
    private CopyResourceService copyResourceService;

    @Operation(summary = "复制页面")
    @PostMapping("copy-page")
    public Restful<?> copyPage(CopyResourceDto copyResourceDto) {
        return copyResourceService.copy(copyResourceDto, CopyPageStrategy.class);
    }
}
