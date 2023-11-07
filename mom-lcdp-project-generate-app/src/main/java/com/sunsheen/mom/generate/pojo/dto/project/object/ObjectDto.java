package com.sunsheen.mom.generate.pojo.dto.project.object;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 基类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObjectDto {

    @Schema(description = "文件的唯一标识")
    @JSONField(name = "id")
    private String id;
}
