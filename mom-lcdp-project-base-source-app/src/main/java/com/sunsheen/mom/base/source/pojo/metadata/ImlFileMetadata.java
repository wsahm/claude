package com.sunsheen.mom.base.source.pojo.metadata;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.List;

/**
 * iml文件结构实体
 * 后续会持续扩张
 */
@Data
public class ImlFileMetadata {


    private Describe describe;

    @Data
    public static class Describe {

        /**
         * 父级目录
         */
        private String parent;

        /**
         * 业务从属关系
         */
        @JSONField(name = "belong_to")
        private String belongTo;

        /**
         * 业务主对象
         */
        @JSONField(name = "primary_obj")
        private String primaryObj;

        /**
         * 前置关系(场景使用)
         * 里面存放文件目录
         */
        private String before;

        /**
         * 后置关系(场景使用)
         * 里面存放文件目录
         */
        private String after;

        /**
         * 用户角色关系(场景使用)
         * 里面存放文件目录
         */
        private List<String> role;
    }
}
