package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SceneMetadata extends BaseMetadata<BaseMetadata.Reference, SceneMetadata.Source> {

    @Data
    public static class Source extends BaseMetadata.Source {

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
