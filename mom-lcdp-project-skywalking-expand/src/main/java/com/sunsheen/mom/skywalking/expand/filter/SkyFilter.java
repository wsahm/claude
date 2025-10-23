package com.sunsheen.mom.skywalking.expand.filter;

import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.skywalking.expand.dto.SkySpacDto;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.SpanRef;
import org.apache.skywalking.apm.toolkit.trace.Tracer;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Configuration
@WebFilter(filterName = "skyFilter", urlPatterns = {"/*"},dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class SkyFilter implements Filter {

    // 组件类型常量
    private static final String COMPONENT_KEY = "component";
    private static final String HTTP_COMPONENT = "Http";
    private static final String DUBBO_COMPONENT = "Dubbo";
    private static final String SPRING_MVC_COMPONENT = "SpringMVC";

    // 协议类型常量
    private static final String PROTOCOL_KEY = "protocol";
    private static final String HTTP_PROTOCOL = "http";
    private static final String HTTPS_PROTOCOL = "https";
    private static final String DUBBO_PROTOCOL = "dubbo";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        // 获取请求头中的数据
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String spacs = httpRequest.getHeader("sky-spacs");

        if (StrUtil.isNotBlank(spacs)) {
            // url解码
            spacs = URLDecoder.decode(spacs, StandardCharsets.UTF_8);
            SkySpacDto spacDto = JSON.parseObject(spacs, SkySpacDto.class);
            createSpan(spacDto, 0, request, response, filterChain);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void createSpan(SkySpacDto spacDto, int level, ServletRequest request, ServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (level == 0) {
            // 创建入口Span
            SpanRef ref = Tracer.createEntrySpan(spacDto.getName(), null);
            setTags(ref, spacDto.getTags());
            setComponentAndProtocol(ref, request); // 设置组件和协议
            Tracer.stopSpan();
            if (Objects.nonNull(spacDto.getChildren())) {
                createSpan(spacDto.getChildren(), level + 1, request, response, filterChain);
            }
            return;
        }

        // 创建本地Span
        SpanRef span = Tracer.createLocalSpan(spacDto.getName());
        setTags(span, spacDto.getTags());
        setComponentAndProtocol(span, request); // 设置组件和协议

        try {
            if (Objects.isNull(spacDto.getChildren())) {
                // 拿到访问接口的路径
                String path = ((HttpServletRequest) request).getRequestURI();
                // 创建本地Span处理实际请求
                SpanRef requestSpan = Tracer.createLocalSpan(path);
                setComponentAndProtocol(requestSpan, request); // 设置组件和协议
                try {
                    filterChain.doFilter(request, response);
                } finally {
                    Tracer.stopSpan();
                }
            } else {
                createSpan(spacDto.getChildren(), level + 1, request, response, filterChain);
            }
        } finally {
            Tracer.stopSpan();
        }
    }

    private void setTags(SpanRef span, Map<String, String> tags) {
        if (Objects.nonNull(tags)) {
            for (Map.Entry<String, String> entry : tags.entrySet()) {
                span.tag(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 设置组件和协议类型
     */
    private void setComponentAndProtocol(SpanRef span, ServletRequest request) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // 设置组件类型
        String componentType = determineComponentType(httpRequest);
        span.tag(COMPONENT_KEY, componentType);

        // 设置协议类型
        String protocol = determineProtocol(httpRequest);
        span.tag(PROTOCOL_KEY, protocol);

        // 设置HTTP相关的标准标签
        setHttpTags(span, httpRequest);
    }

    /**
     * 根据请求判断组件类型
     */
    private String determineComponentType(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String userAgent = request.getHeader("User-Agent");

        // 根据URI路径判断组件类型
        if (uri.contains("/dubbo/")) {
            return DUBBO_COMPONENT;
        } else if (uri.contains("/api/") || uri.endsWith(".json") || uri.endsWith(".xml")) {
            return SPRING_MVC_COMPONENT;
        } else if (userAgent != null && userAgent.contains("Apache-HttpClient")) {
            return HTTP_COMPONENT;
        }

        return SPRING_MVC_COMPONENT; // 默认类型
    }

    /**
     * 根据请求判断协议类型
     */
    private String determineProtocol(HttpServletRequest request) {
        String protocol = request.getProtocol();
        String scheme = request.getScheme();

        if (scheme.equalsIgnoreCase("https")) {
            return HTTPS_PROTOCOL;
        } else if (protocol.toUpperCase().contains("DUBBO")) {
            return DUBBO_PROTOCOL;
        }

        return HTTP_PROTOCOL; // 默认HTTP协议
    }

    /**
     * 设置HTTP相关的标准标签
     */
    private void setHttpTags(SpanRef span, HttpServletRequest request) {
        // HTTP方法
        span.tag("http.method", request.getMethod());

        // HTTP URL
        StringBuffer url = request.getRequestURL();
        String queryString = request.getQueryString();
        if (queryString != null) {
            url.append("?").append(queryString);
        }
        span.tag("http.url", url.toString());

        // HTTP状态码（需要在请求完成后设置）
        span.tag("http.status_code", "200"); // 默认值，实际应该在响应中获取

        // 用户代理
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            span.tag("http.user_agent", userAgent);
        }

        // 客户端IP
        String clientIP = getClientIP(request);
        span.tag("http.client_ip", clientIP);
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}