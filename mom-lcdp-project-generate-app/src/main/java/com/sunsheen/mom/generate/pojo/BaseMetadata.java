package com.sunsheen.mom.generate.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

@Data
public class BaseMetadata {
    /**
     * 工程模型解释器的版本
     */
    @JSONField(name = "model_version")
    private String modelVersion;
}
