package com.sunsheen.mom.generate.pojo.metadata.component;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import lombok.Data;

import java.util.List;

/**
 * 虚服务构件
 */
@Data
public class ServiceCompMetadata extends BaseCompMetadata<ServiceCompMetadata.Reference, BaseMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 服务组件域业务逻辑流的关联关系
         */
        public List<String> bizFlow;
    }
}
