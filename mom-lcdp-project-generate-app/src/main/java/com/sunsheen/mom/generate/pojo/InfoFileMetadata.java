package com.sunsheen.mom.generate.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * info文件结构实体
 */
@Data
public class InfoFileMetadata {

    private Describe describe;

    @Data
    public static class Describe {
        /**
         * id  采用三十二为UUID
         */
        private String id;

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
        private String desc;

        /**
         * 创建人
         */
        @JSONField(name = "create_user_id")
        private String createUserId;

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
