package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 对象->服务实体
 */
@Data
@AllArgsConstructor
public class ServiceCompMetadata extends BaseMetadata<ServiceCompMetadata.Meta,ServiceCompMetadata.Reference, Map> {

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
        /**
         * 页面构件参数
         */
        public String args;
        /**
         * 页面构件返回值格式
         */
        public String ret;
    }
    @Data
    public static class Reference extends BaseMetadata.Reference{
        /**
         * 服务组件域业务逻辑流的关联关系
         */
        public List<String> busiFlow;
    }

}
