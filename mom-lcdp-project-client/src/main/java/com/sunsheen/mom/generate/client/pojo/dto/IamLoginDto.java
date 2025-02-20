package com.sunsheen.mom.generate.client.pojo.dto;

import lombok.Data;

@Data
public class IamLoginDto {

    private String account;
    private String password;
    private String authentication;
}
