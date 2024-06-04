package com.sunsheen.mom.common.utils;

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

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        return requestAttributes == null ? null : requestAttributes.getRequest();
    }
}
