package com.sunsheen.mom.generate.controller.project.log;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.generate.pojo.dto.log.OperateLogLimitDto;
import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import com.sunsheen.mom.generate.service.OperateLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "用户操作日志")
@RestController
@RequestMapping("operate-log")
public class OperateLogController {
    @Resource
    private OperateLogService operateLogService;

    @Operation(summary = "获取用户操作日志")
    @GetMapping("list")
    public Restful<List<LogEntity>> list(OperateLogLimitDto params) {
        Page<LogEntity> list = operateLogService.list(params);
        return Restful.<List<LogEntity>>builder().data(list.getContent()).count((int) list.getTotalElements()).build();
    }
}
