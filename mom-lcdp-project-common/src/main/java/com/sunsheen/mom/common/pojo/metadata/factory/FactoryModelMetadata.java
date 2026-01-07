package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

import java.util.Map;

/**
 * 工厂模型流程
 * @author ws
 * @date 2025年5月25日
 */
@Data
public class FactoryModelMetadata extends BaseMetadata<BaseMetadata.Meta, FactoryModelMetadata.Reference, FactoryModelMetadata.Source> {
	@Data
    public static class Reference extends BaseMetadata.Reference {
    }
    
    @Data
	public static class Source extends BaseMetadata.Source {
		private String original;
        /**
         * 模型摄像机视角
         */
        private Map<String, Object> camera;
        /**
         * 模型背景
         */
        private Map<String, Object> back;
	}
}
