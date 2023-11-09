package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class SceneMetadata extends BaseMetadata<BaseMetadata.Meta, SceneMetadata.Reference, SceneMetadata.Source> {


    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 主业务域
         */
        private String mainBizDomain;

        /**
         * 主业务对象
         */
        private String mainBizObject;

        /**
         * 关联业务域
         */
        private List<String> associateDomain;

        /**
         * 前置场景
         */
        private String preScene;
    }


    @Data
    public static class Source extends BaseMetadata.Source {

        /**
         * 主业务对象的属性
         */
        private Map<String, Object> arguments;

        /**
         * 关联业务域对象
         */
        private List<Map<String, Object>> associateDomain;

        /**
         * 主业务域
         */
        private Map<String, Object> mainBizDomain;

        /**
         * 工作流数据
         */
        private Map<String, Object> flow;

        /**
         * 工作流数据
         */
        private Map<String, FlowData> flowData;

        /**
         * 业务对象
         */
        private Map<String, Object> mainBizObject;

        /**
         * 前置场景
         */
        private Map<String, Object> preScene;

        /**
         * 对象数据集合
         */
        private FlowData objectData;

        public Source() {
            arguments = new HashMap<>();
            associateDomain = new ArrayList();
            mainBizDomain = new HashMap<>();
            flow = new HashMap<>();
            flowData = new HashMap<>();
            mainBizObject = new HashMap<>();
            preScene = new HashMap<>();
            objectData = new FlowData();
        }
    }

    @Data
    public static class FlowData {
        private List<String> role;

        private List<String> data;

        private List<Service> Service;

        public FlowData() {
            role = new ArrayList<>();
            data = new ArrayList<>();
            Service = new ArrayList<>();
        }
    }

    @Data
    @AllArgsConstructor
    public static class Service {
        String code;
        String type;
    }
}
