package com.sunsheen.mom.skywalking.expand.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Slf4j
@Configuration
@WebFilter(filterName = "skyFilter", urlPatterns = {"/*"},dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class SkyFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        filterChain.doFilter(request, response);
    }

}