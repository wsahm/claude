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
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        // 获取请求头中的数据
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String spacs = httpRequest.getHeader("sky-spacs");
        // url解码
        spacs = URLDecoder.decode(spacs, StandardCharsets.UTF_8);
        if (StrUtil.isNotBlank(spacs)) {
            SkySpacDto spacDto = JSON.parseObject(spacs, SkySpacDto.class);
            createSpan(spacDto, 0, request, response, filterChain);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void createSpan(SkySpacDto spacDto, int level,ServletRequest request, ServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 设置开始
        if (level == 0) {
            SpanRef ref = Tracer.createEntrySpan(spacDto.getName(), null);
            setTags(ref, spacDto.getTags());
            Tracer.stopSpan();
            if (Objects.nonNull(spacDto.getChildren())) {
                createSpan(spacDto.getChildren(), level + 1, request, response, filterChain);
            }
            return;
        }
        // 创建自己
        SpanRef span = Tracer.createLocalSpan(spacDto.getName());
        setTags(span, spacDto.getTags());
        try {
            if (Objects.isNull(spacDto.getChildren())) {
                // 拿到访问接口的路径
                String path = ((HttpServletRequest) request).getRequestURI();
                // 创建退出的
                Tracer.createLocalSpan(path);
                try {
                    filterChain.doFilter(request, response);
                }finally {
                    Tracer.stopSpan();
                }
            }else {
                createSpan(spacDto.getChildren(), level + 1, request, response, filterChain);
            }
        }finally {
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
}
