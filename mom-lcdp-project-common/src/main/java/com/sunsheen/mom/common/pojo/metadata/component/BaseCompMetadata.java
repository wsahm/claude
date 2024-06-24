package com.sunsheen.mom.common.pojo.metadata.component;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

@Data
public class BaseCompMetadata<T1 extends BaseMetadata.Reference, T2 extends BaseMetadata.Source>
        extends BaseMetadata<BaseCompMetadata.Meta, T1, T2> {

    @Data
    public static class Meta extends BaseMetadata.Meta {
        /**
         * 页面构件缩略图（Base64）
         */
        public String compView;
        /**
         * 页面构件Demo（演示图base64）
         */
        public String compDemo;

        public String icon;
    }
}
