package com.sunsheen.mom.common.pojo.metadata.component;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 业务组件元数据
 * @author ws
 */
@Data
public class BusinessComponentMetadata extends BaseCompMetadata<BusinessComponentMetadata.Reference, BusinessComponentMetadata.Source> {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Source extends BaseMetadata.Source {
        private PageComponentsMetadata pageComponentsMetadata;
        /**
         * 依赖的组件code
         */
        private List<String> refComponents;
        /**
         * 所属域
         */
        private String domainCode;
        /**
         * 主业务域类型
         */
        private String domainType;
    }
}