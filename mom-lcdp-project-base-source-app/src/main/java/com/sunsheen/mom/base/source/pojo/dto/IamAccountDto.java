package com.sunsheen.mom.base.source.pojo.dto;

import lombok.Data;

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

}
