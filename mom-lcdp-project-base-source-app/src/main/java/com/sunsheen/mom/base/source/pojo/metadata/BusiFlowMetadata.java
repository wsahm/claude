package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 业务逻辑流文件格式定义
 */
@Data
@AllArgsConstructor
public class BusiFlowMetadata extends BaseMetadata<BaseMetadata.Meta, BusiFlowMetadata.Reference, Map<String, Object>> {

    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 业务逻辑流与业务逻辑流构件绑定关系
         */
        private List<BusiFlowCompMetadata> busiFlowComps;
    }
    /**
     * 逻辑流下的组件信息
     */
    public List<BusiFlowCompMetadata> component;
}
