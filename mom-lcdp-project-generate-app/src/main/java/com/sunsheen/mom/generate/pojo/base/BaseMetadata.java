package com.sunsheen.mom.generate.pojo.base;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * 顶级继承类,所有写入文件的树形都必须含有这个属性
 */
@Data
public class BaseMetadata {
    /**
     * 工程模型解释器的版本
     */
    @JSONField(name = "model_version")
    private String modelVersion;
}
