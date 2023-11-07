package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.BizFlowCompMetadata;
import lombok.Data;

import java.util.List;

/**
 * 业务逻辑流文件格式定义
 */
@Data
public class BizFlowMetadata extends BaseMetadata<BaseMetadata.Meta, BizFlowMetadata.Reference, BaseMetadata.Source> {

    public BizFlowCompMetadata component;

    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 业务逻辑流与业务逻辑流构件绑定关系
         */
        private List<String> flowComp;
    }
}
