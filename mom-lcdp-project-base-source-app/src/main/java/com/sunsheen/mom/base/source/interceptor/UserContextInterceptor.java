package com.sunsheen.mom.base.source.interceptor;

import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

/**
 * 拦截请求，解析{@link HttpServletRequest}的用户信息和IP地址
 * 放入{@link UserContext}中，并在请求结束时，清理相关数据
 *
 * @author wangning
 * @see UserContext
 */
public class UserContextInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        UserContext.setCurrentUser(TokenUtil.getTokenUser());
        getIpAddress(request).ifPresent(UserContext::setCurrentIp);
        return true;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        UserContext.clear();
    }

    private static Optional<String> getIpAddress(HttpServletRequest request) {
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

        return Optional.of("0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip);
    }
}
