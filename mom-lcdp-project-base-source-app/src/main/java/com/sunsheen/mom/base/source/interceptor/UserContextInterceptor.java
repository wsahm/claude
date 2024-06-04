package com.sunsheen.mom.base.source.interceptor;

import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;
import java.util.Optional;

/**
 * 拦截请求，解析{@link HttpServletRequest}的用户信息和IP地址
 * 放入{@link UserContext}中，并在请求结束时，清理相关数据
 *
 * @author wangning
 * @see UserContext
 */
@Slf4j
public class UserContextInterceptor implements HandlerInterceptor {
    private static final String TOKEN = "token";
    private static final String DAS_ACCESS_TOKEN = "das-access-token";
    private static final String DAS_ACCESS_REFRESH_TOKEN = "das-access-refresh-token";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        getUserForm(request).ifPresent(UserContext::setCurrent);
        getIpAddressForm(request).ifPresent(UserContext::setCurrent);
        return true;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) {
        UserContext.clear();
    }

    private static Optional<InetAddress> getIpAddressForm(HttpServletRequest request) {
        if (request == null) {
            return Optional.empty();
        }
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forwarded-For");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip.contains(",")) {
            ip = ip.split(",")[0];
        }

        try {
            return Optional.of(InetAddress.getByName(ip));
        } catch (UnknownHostException e) {
            log.error("IP解析出错：{}", e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<User> getUserForm(HttpServletRequest request) {
        if (Objects.isNull(request)) {
            return Optional.empty();
        }
        User user = TokenUtil.getTokenUser();
        if (user != null && user.getUserid() != null) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}
