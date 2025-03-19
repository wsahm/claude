package com.sunsheen.mom.generate.client.pojo.dto;

import lombok.Data;

@Data
public class StBase64UserDto {

    private String appId;

    private Long generateTime;

    private Long exp;
    
    private String userId;

}
