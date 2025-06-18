package com.sunsheen.mom.tj.client.pojo.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 创建场景参数
 * @author ws
 */
@Data
@Builder
public class ScenarioDto {
    /**
     * 场景名称
     */
    private String service_name;
    /**
     * 所属专题id
     */
    private String app_id;
    /**
     * 场景id
     */
    private String id;
}
