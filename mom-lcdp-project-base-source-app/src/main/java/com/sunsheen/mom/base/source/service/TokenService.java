package com.sunsheen.mom.base.source.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.sunsheen.mom.base.source.pojo.entity.User;

import java.util.Date;

//token 下发
@Service
public class TokenService {

    @Autowired
    private CommonParameterCfg commonParameterUtil;

    public String getToken(User user) {
        Date start = new Date();
        //一小时有效时间
        long currentTime = System.currentTimeMillis() + commonParameterUtil.getLoginTimeout();
        Date end = new Date(currentTime);
        String token = "";
        user.setUsericon("");
        token = JWT.create().withAudience(JSON.toJSONString(user)).withIssuedAt(start).withExpiresAt(end).sign(Algorithm.HMAC256(user.getPassword()));
        return token;
    }

    public String commonToken(String checkCode) {
        Date start = new Date();
        //一分钟有效时间
        long currentTime = System.currentTimeMillis() + commonParameterUtil.getExpireTime();
        Date end = new Date(currentTime);
        String token = "";
        token = JWT.create().withAudience(checkCode).withIssuedAt(start).withExpiresAt(end).sign(Algorithm.HMAC256(checkCode));

        return token;
    }
}
