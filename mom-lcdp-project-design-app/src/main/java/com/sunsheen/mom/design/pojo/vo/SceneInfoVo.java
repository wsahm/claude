package com.sunsheen.mom.design.pojo.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneInfoVo {
    /**
     * 主键ID
     */
    private String id;
    /**
     * 场景名称
     */
    private String name;
    /**
     * 场景编码（唯一标识）
     */
    private String code;
    /**
     * 场景描述
     */
    private String description;
    /**
     * 业务主对象（场景关联的核心业务实体）
     */
    private String businessMasterObject;
    /**
     * 业务规则
     */
    private List<String> businessRuleList;
    /**
     * 主业务对象
     */
    private String  mainObject;
    /**
     * 其他业务对象
     */
    private String otherObjects;
    /**
     * 流程图
     */
    private String flowChart;
}
