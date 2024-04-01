package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.FlowDataMetadata;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class SceneUnitMetadata extends BaseMetadata<BaseMetadata.Meta, SceneUnitMetadata.Reference, SceneUnitMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 主业务对象的编码
         */
        private String mainBizObject;

        /**
         * 对象数据
         */
        private FlowDataMetadata objectData;
    }

    @Data
    public static class Source extends BaseMetadata.Source {
        
        /**
         * 来源
         */
        private String original;

        /**
         * 工作流原始数据
         */
        private Map<String, Object> flow;

        /**
         * 工作流数据
         */
        private Map<String, FlowDataMetadata> flowData;

        /**
         * 主业务对象
         */
        private Map<String, Object> mainBizObject;

        public Source() {
            flow = new HashMap<>();
            mainBizObject = new HashMap<>();
            flowData = new HashMap<>();
        }
    }

}
