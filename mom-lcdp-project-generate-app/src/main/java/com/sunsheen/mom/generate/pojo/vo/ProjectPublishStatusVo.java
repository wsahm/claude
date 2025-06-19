package com.sunsheen.mom.generate.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 项目发布状态返回对象
 * @author ws
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectPublishStatusVo {
    @Schema(title = "项目发布状态")
    private String status;
    @Schema(title = "项目发布进度, 最大100")
    private int progress = 0;
}
