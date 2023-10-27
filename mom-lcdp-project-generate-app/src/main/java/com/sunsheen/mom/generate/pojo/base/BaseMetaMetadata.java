package com.sunsheen.mom.generate.pojo.base;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * 所有的文件中都要有的描述信息
 */
@Data
public class BaseMetaMetadata extends BaseMetadata {

    private Meta meta;

    @Data
    public static class Meta {

        /**
         * 物质编码
         */
        private String name;

        /**
         * 中文名称
         */
        @JSONField(name = "as_name")
        private String asName;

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
        @JSONField(name = "create_user")
        private String createUser;

        /**
         * 创建时间戳  采用13位的时间戳
         */
        @JSONField(name = "create_time")
        private long createTime;

        /**
         * 修改时间戳  采用13位的时间戳
         */
        @JSONField(name = "update_time")
        private long updateTime;
    }
}
