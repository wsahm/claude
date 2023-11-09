package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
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
    }

    @Data
    public static class Source extends BaseMetadata.Source {

        private Map<String, Object> flow;

        /**
         * 主业务对象
         */
        private Map<String, Object> mainBizObject;

        public Source() {
            flow = new HashMap<>();
            mainBizObject = new HashMap<>();
        }
    }

}
