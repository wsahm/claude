package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskDto {

    @Schema(title = "任务名称", description = "内外部接口名称")
    private String taskTitle;

    @Schema(title = "任务描述")
    private String taskDescription;

    @Schema(title = "工程名字")
    private String projectId;

}
