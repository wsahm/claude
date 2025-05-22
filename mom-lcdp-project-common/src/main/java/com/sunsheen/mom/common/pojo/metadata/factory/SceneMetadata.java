package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 工厂模型计划文件格式定义
 */
@Data
public class SceneMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, SceneMetadata.Source> {
    @Data
    public static class Source extends BaseMetadata.Source {
        private Long sceneId;
        private String sceneName;
        private Integer seq;
    }
}
