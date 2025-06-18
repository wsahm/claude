package com.sunsheen.mom.generate.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 工厂页面视图
 */
@Data
@Builder
public class FactoryViewVo {
    /**
     * 场景
     */
    @Schema(title = "场景")
    private Object scenario;
    /**
     * 页面
     */
    @Schema(title = "页面")
    private Object page;
}
