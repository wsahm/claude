package com.sunsheen.mom.generate.pojo.dto.object;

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

    @Schema(description = "文件名")
    @JSONField(name = "full_path")
    private String fullPath;
}
