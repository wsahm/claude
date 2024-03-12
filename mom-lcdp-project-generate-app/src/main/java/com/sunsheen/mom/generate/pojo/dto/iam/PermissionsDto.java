package com.sunsheen.mom.generate.pojo.dto.iam;

import lombok.Data;

import java.util.List;

@Data
public class PermissionsDto {
    private String code;
    private List<Permission> permissions;


    @Data
    public static class Permission {
        /**
         * 页面编码
         */
        private String code;

        /**
         * 页面名字
         */
        private String name;

        /**
         * 页面地址
         */
        private String resource;

        /**
         * 图标
         */
        private String ext;

        /**
         * 顺序，以此排序
         */
        private int sequence;

    }
}
