package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DeployProcessDto;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.service.DeployProcessService;
import com.sunsheen.mom.generate.service.DeployRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部署流程管理")
@RestController
@RequestMapping("/deploy-process")
public class DeployProcessController {
    @Resource
    private DeployProcessService deployProcessService;

    @Operation(summary = "上传部署流程")
    @PostMapping("save")
    public Restful<String> save(@RequestBody DeployProcessDto deployProcessDto) {
        return deployProcessService.save(deployProcessDto);
    }

    @Operation(summary = "根据部署记录id查询流程")
    @GetMapping("query-by-deploy-record-id")
    public Restful<List<DeployPrecessEntity>> queryByDeployRecordId(@RequestParam("deployRecordId") String deployRecordId) {
        return deployProcessService.queryByDeployRecordId(deployRecordId);
    }
}
