package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class SceneMetadata extends BaseMetadata<BaseMetadata.Meta,SceneMetadata.Reference, Map> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 前置场景的编码
         */
        private String preScene;
        /**
         * 主对象的编码
         */
        private String mainBizObject;
        /**
         * 所属域的编码
         */
        private String mainBizDomain;
        /**
         * 当前关联域的编码
         */
        private List<String> associateDoamin;
        /**
         * 当前所属域的编码
         */
        private String belongDomain;
        /**
         * 当前所属域的编码
         */
        private String belongSubDomain;
    }

    @Data
    public static class Source {

        /**
         * 主业务对象的属性
         */
        private Map<String, Object> arguments;

        /**
         * 前置场景
         */
        private Map<String, Object> preScene;

        /**
         * 主业务域
         */
        private Map<String, Object> bizDomain;

        /**
         * 业务对象
         */
        private Map<String, Object> object;

        /**
         * 关联业务域对象
         */
        private List<Map<String, Object>> associateDomain;

        /**
         * 工作流数据
         */
        private Map<String, Object> flow;
    }
}
