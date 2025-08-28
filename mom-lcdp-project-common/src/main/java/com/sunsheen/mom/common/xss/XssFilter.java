package com.sunsheen.mom.common.xss;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import jakarta.annotation.Resource;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * XSS过滤
 *
 * @author Mark sunlightcs@gmail.com
 */
@Slf4j
@WebFilter(filterName = "xssFilter", urlPatterns = "/*", asyncSupported = true)
public class XssFilter implements Filter {
    @Resource
    private RequestMappingHandlerMapping requestMappingHandlerMapping;

	@Override
	public void init(FilterConfig config) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HandlerExecutionChain handlerExecutionChain = requestMappingHandlerMapping.getHandler((HttpServletRequest) request);
            if (Objects.nonNull(handlerExecutionChain)) {
                HandlerMethod handlerMethod = (HandlerMethod)handlerExecutionChain.getHandler();
                NotFilterXss xss = handlerMethod.getMethodAnnotation(NotFilterXss.class);
                if (Objects.nonNull(xss)) {
                    chain.doFilter(request, response);
                    return;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        XssHttpServletRequestWrapper xssRequest = new XssHttpServletRequestWrapper(
				(HttpServletRequest) request);
		chain.doFilter(xssRequest, response);
	}

	@Override
	public void destroy() {
	}

}