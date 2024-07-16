package com.sunsheen.mom.common.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class IamAccountDto {

    private String id;

    private String account;

    private String name;

    private String password;

    private UserEntity user;

    private Long lastLoginTime;

    private Long updateTime;

    private Long createTime;

    private String description;

    private List<RoleEntity> roles;


    @Data
    public static class UserEntity {

        private String id;

        private String name;

        private String avatar;

        private String email;

        private String phone;

        private String sex;

        private Long birth;

        private String description;

        private Long createTime;

        private Long updateTime;

    }

    @Data
    public static class RoleEntity {

        private String id;

        private String code;

        private String name;

        private RoleEntity parent;

    }
}
