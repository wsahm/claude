package com.sunsheen.mom.generate.pojo;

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
         * 父级目录_后面的13位时间戳
         */
        private String parent;

        /**
         * 前置关系(场景使用)
         * 里面存放文件目录_后面的13位时间戳
         */
        private String before;

        /**
         * 后置关系(场景使用)
         * 里面存放文件目录_后面的13位时间戳
         */
        private String after;

        /**
         * 场景关联的角色信息
         * 里面存放文件目录_后面的13位时间戳
         */
        private List<String> role;
    }
}
