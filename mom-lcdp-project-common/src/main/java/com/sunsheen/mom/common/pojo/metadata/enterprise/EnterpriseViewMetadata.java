package com.sunsheen.mom.common.pojo.metadata.enterprise;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 企业运营管控视图文件格式定义
 */
@Data
public class EnterpriseViewMetadata extends BaseMetadata<BaseMetadata.Meta, EnterpriseViewMetadata.Reference, EnterpriseViewMetadata.Source> {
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
