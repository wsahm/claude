package com.sunsheen.mom.generate.pojo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * .oml文件实体
 */
@Data
public class OmlMetadata {

    /**
     * key为物资编码
     */
    private Map<String, Reference> reference;


    @Data
    public static class Reference {
        /**
         * 物资编码
         */
        private String code;

        /**
         * 直属父级的物资编码
         */
        private String belong;

        /**
         * 子集
         */
        private List<String> children;

        /**
         * 其他的关联关系
         */
        private List<String> reference;

        public Reference() {
            children = new ArrayList<>();
            reference = new ArrayList<>();
        }

    }

}
