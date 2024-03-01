package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.List;

@Data
public class UserIAM {
    private String id;
    private String account;
    private String avatar;
    private String name;
    private String password;
    private String email;
    private String phone;
    private String type;
    private String lastLogin;
    private String register;
    private String totalTime;
    private String sex;
    private String birth;
    private String age;
    private String descrip;
    private String currentId;
    private String accountDataSource;
    private List roles;
    private String department;
    private String sourceId;
}
