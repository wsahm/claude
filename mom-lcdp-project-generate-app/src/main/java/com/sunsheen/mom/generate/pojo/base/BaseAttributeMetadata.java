package com.sunsheen.mom.generate.pojo.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接口实体的共同属性
 */
@Data
public class BaseAttributeMetadata {

    /**
     * uuid
     */
    private String id;

    /**
     * 属性名称
     */
    private String name;
    /**
     * 属性类型
     */
    private String type;
}
