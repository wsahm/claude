package com.sunsheen.mom.common.pojo.metadata;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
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
        private ObjectDataMetadata objectData;
        /**
         * 数据模型
         */
        private List<String> dataModels;
        
    }

    @Data
    public static class Source extends BaseMetadata.Source {

        /**
         * 来源
         */
        private String original;
        
        /**
         * 时序图地址，TODO 结构化
         */
        private String url;

        /**
         * 关联结构图数据
         */
        private Flow flow;

        /**
         * 结构图中节点标识与其对应的数据信息
         */
        private Map<String, ObjectDataMetadata> flowData;

        /**
         * 主业务对象
         */
        private Map<String, Object> mainBizObject;

        public Source() {
            flow = new Flow();
            mainBizObject = new HashMap<>();
            flowData = new HashMap<>();
        }
    }


    @Data
    public static class Flow {

        private Map<String, Object> layoutOptions;

        private Integer $H;

        private List<FlowChildren> children;

        private List<Map<String, Object>> edges;

        private Integer x;

        private Integer width;

        private Integer y;

        private String id;

        private Integer height;
    }

    @Data
    public static class FlowChildren {

        private String asName;

        private String shape;

        private Integer $H;

        private Integer width;

        private Integer x;

        private Integer y;

        private String id;

        private String label;

        private Integer height;
    }

}
