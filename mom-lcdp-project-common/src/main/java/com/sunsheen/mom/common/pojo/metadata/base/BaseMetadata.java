package com.sunsheen.mom.common.pojo.metadata.base;

import lombok.Data;

/**
 * 所有的文件中都要有的描述信息
 */
@Data
public class BaseMetadata<T0 extends BaseMetadata.Meta, T1 extends BaseMetadata.Reference, T2 extends BaseMetadata.Source> extends BaseModelMetadata {

    /**
     * 存放元数据
     */
    public T0 meta;

    /**
     * 存放引用关系
     */
    public T1 reference;

    /**
     * 存放文件源数据
     */
    public T2 source;


    @Data
    public static class Meta {

        /**
         * 物质编码
         */
        private String code;

        /**
         * 中文名称
         */
        private String name;

        /**
         * 版本  初始版本1.0
         */
        private String version;

        /**
         * 描述信息
         */
        private String describe;

        /**
         * 创建人
         */
        private String creator;

        /**
         * 创建时间戳  采用13位的时间戳
         */
        private long createTime;

        /**
         * 修改时间戳  采用13位的时间戳
         */
        private long updateTime;
    }


    @Data
    public static class Reference {
        /**
         * 直属,只到父级别
         */
        public String belong;
        /**
         * 在基础资源库中的版本
         */
        private String baseResourceVersion;
    }


    @Data
    public static class Source {
        
    }


}
