package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.object.ObjectDataMetadata;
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
        private Flow flow;

        /**
         * 工作流数据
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
