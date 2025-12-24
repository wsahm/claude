package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.service.DeployRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部署记录管理")
@RestController
@RequestMapping("/deploy-process")
public class DeployRecordController {
    @Resource
    private DeployRecordService deployRecordService;

    @Operation(summary = "根据部署包id查询部署记录")
    @GetMapping("query-by-deploy-package-id")
    public Restful<List<DeployRecordEntity>> queryByDeployPackageId(@RequestParam("deployPackageId") String deployPackageId) {
        return deployRecordService.queryByDeployPackageId(deployPackageId);
    }
}
