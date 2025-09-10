package com.sunsheen.mom.common.pojo.metadata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import lombok.Data;

@Data
public class SceneMetadata extends BaseMetadata<BaseMetadata.Meta, SceneMetadata.Reference, SceneMetadata.Source> {
	/**
	 * 场景父级应该是工厂
	 * @author zhengfan
	 * @date 2025年5月27日
	 */
    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 主业务域
         */
        private String mainBizDomain;
        /**
         * 主业务域类型
         */
        private String mainBizDomainType;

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

        /**
         * 直属域
         */
        private String belongDomain;

        /**
         * 直属子域
         */
        private String belongSubDomain;

        /**
         * 对象数据
         */
        private ObjectDataMetadata objectData;

        /**
         * 需求id
         */
        private Long reqId;
        /**
         * 需求名
         */
        private String reqName;
        
        private String processDefinitionId;
        
    }


    @Data
    public static class Source extends BaseMetadata.Source {

        /**
         * 来源
         */
        private String original;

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
         * 业务图活动图数据
         */
//        private Map<String, Object> flow;
        
        private SceneFlowMetadata flow;

        /**
         * 结构图中节点与其对应的数据
         */
        private Map<String, ObjectDataMetadata> flowData;

        /**
         * 业务对象
         */
        private Map<String, Object> mainBizObject;

        /**
         * 前置场景
         */
        private Map<String, Object> preScene;
        
        /**
         * 复用等级
         */
        private Map<String, Object> reuseLevelData;

        /**
         * 对象数据集合
         */
        private ObjectDataMetadata objectData;

        public Source() {
            arguments = new HashMap<>();
            associateDomain = new ArrayList<>();
            mainBizDomain = new HashMap<>();
            flow = new SceneFlowMetadata();
            flowData = new HashMap<>();
            mainBizObject = new HashMap<>();
            preScene = new HashMap<>();
            objectData = new ObjectDataMetadata();
        }
    }
}
