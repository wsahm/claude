package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 工厂模型工厂视图文件格式定义
 */
@Data
public class FactoryViewMetadata extends BaseMetadata<BaseMetadata.Meta, FactoryViewMetadata.Reference, FactoryViewMetadata.Source> {
    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 对应的场景id
         */
        private String viewId;
        /**
         * 对应的页面id
         */
        private String pageId;
    }
    
    @Data
	public static class Source extends BaseMetadata.Source {
        private String original;
	}
}
