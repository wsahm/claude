package com.sunsheen.mom.common.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWT;
import com.sunsheen.mom.common.exception.DasException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class TokenUtil {

    private static final String TOKEN = "token";
    private static final String DAS_ACCESS_TOKEN = "das-access-token";
    private static final String DAS_ACCESS_REFRESH_TOKEN = "das-access-refresh-token";

    public static String getToken() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "";
        }
        String token = request.getHeader(TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        token = request.getHeader(DAS_ACCESS_TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        token = request.getHeader(DAS_ACCESS_REFRESH_TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        return "";
    }

    public static String getRefreshToken() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "";
        }
        String token = request.getHeader(DAS_ACCESS_REFRESH_TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        return "";
    }

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        return requestAttributes == null ? null : requestAttributes.getRequest();
    }

    /**
     * 解析token为对象
     *
     * @param token
     * @return
     */
    public static JWTPayload parse(String token, String secret) {
        return parse(token, false, secret);
    }

    public static JWTPayload parse(String token, boolean isAllowNull, String secret) {
        if (isAllowNull) {
            if (StrUtil.isEmpty(token)) {
                return new JWTPayload();
            }
        }
        if (StrUtil.isEmpty(token)) {
            throw new DasException("token字符串为空");
        }
        if (secret == null) {
            throw new DasException("未设置JWT密钥。");
        }
        boolean isAvalid = cn.hutool.jwt.JWTUtil.verify(token, secret.getBytes());
        if (!isAvalid) {
            throw new DasException("Token 格式无效");
        }

        JWT jwt = cn.hutool.jwt.JWTUtil.parseToken(token);
        return BeanUtil.toBean(jwt.getPayload().getClaimsJson(), JWTPayload.class);
    }
}
