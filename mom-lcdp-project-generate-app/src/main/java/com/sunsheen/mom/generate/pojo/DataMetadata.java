package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseAttributeMetadata;
import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 对象->数据对象的数据实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataMetadata extends BaseMetaMetadata {

    private Source source;

    @Data
    public static class Source {
        private List<Attribute> attributes;
    }

    @Data
    public static class Attribute extends BaseAttributeMetadata {
    }
}
