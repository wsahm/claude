package com.sunsheen.mom.generate.pojo.metadata.base;

import lombok.Data;

/**
 * 顶级继承类,所有写入文件的树形都必须含有这个属性
 */

@Data
public class BaseModelMetadata {
    /**
     * 工程模型解释器的版本
     */
    private String modelVersion;
}
