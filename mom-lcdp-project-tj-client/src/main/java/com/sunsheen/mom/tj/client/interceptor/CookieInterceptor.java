package com.sunsheen.mom.tj.client.interceptor;

import com.sunsheen.mom.tj.client.manager.SessionManager;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.http.HttpHeaders;

/**
 * Feign拦截器
 * @author ws
 */
public class CookieInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        if (SessionManager.getSession() != null) {
            template.header(HttpHeaders.COOKIE, SessionManager.getSession());
        }
    }
}