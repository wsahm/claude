package com.sunsheen.mom.generate.test;

import cn.hutool.core.codec.Base64;
import cn.hutool.json.JSONUtil;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

public class Base64Test {


    @Test
    public void getBase64() {
        String a = Base64.encode("28401322");
        System.out.println(a);
    }

    @Test
    public void getBase64SubUserId() {
        String jwt = "eyJhBCciOiJIUzUxMiJ9.eyJhcHBJZCI6InBvcnFhbCIsImdlbmVyYXRlVGltZSI6MTcOMjMCMjkzMTk4NywiZXhwIjoxNzQzMjA20TMxLCJ1c2VySWQiOiTxODUWMjk4NCJ9.AdekViI5syxrHIoD_1RJT47j2XWxFWZKPgD5xObY4WY8Xrp2_bwMFPs5is_bGF_VOqal5yAYTOEKrw4bQ2IKjg";
        String jtoken = Base64.decodeStr(jwt, StandardCharsets.UTF_8);
        System.out.println(jtoken);
        jtoken = "{\"alg\":\"HS512\"}{\"appId\":\"protal\",\"generateTime\":1742287919597,\"exp\":1743151919,\"userId\":\"28401322\"}1111111";
        jtoken = jtoken.substring(jtoken.indexOf("}") + 1);
        jtoken = jtoken.substring(0, jtoken.indexOf("}") + 1);
        System.out.println(jtoken);
        Base64SubUser base64SubUser = JSONUtil.toBean(jtoken, Base64SubUser.class);
        System.out.println(base64SubUser.getUserId());


    }

    @Data
    public static class Base64SubUser {
        private String appId;
        private Long generateTime;
        private Long exp;
        private String userId;
    }

}
