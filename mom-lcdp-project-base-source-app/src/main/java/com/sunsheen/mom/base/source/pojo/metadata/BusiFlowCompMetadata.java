package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

/**
 * 业务逻辑流文件格式定义
 */
@Data
@AllArgsConstructor
public class BusiFlowCompMetadata extends BaseMetadata<BusiFlowCompMetadata.Meta, BaseMetadata.Reference, Map<String, Object>> {

    @Data
    public static class Meta extends BaseMetadata.Meta{
        /**
         * 页面构件缩略图（Base64）
         */
        public String compView;
        /**
         * 页面构件Demo（演示图base64）
         */
        public String compDemo;
    }

}
