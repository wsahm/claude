package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;

public class TokenUtil extends com.sunsheen.mom.common.utils.TokenUtil {

    public static String getTokenUserId() {
        // 取出token
        User user = getTokenUser();
        return user.getId();
    }

    public static User getTokenUser() {
        // 取出token
        String token = getToken();
        if (CharSequenceUtil.isEmpty(token)) {
            return new User();
        }
        User user = JWTUtil.parse(getRequest());
        return user;
    }
}
