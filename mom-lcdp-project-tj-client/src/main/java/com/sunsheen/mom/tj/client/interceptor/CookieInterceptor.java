package com.sunsheen.mom.tj.client.interceptor;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;
import com.sunsheen.mom.tj.client.manager.SessionManager;
import com.sunsheen.mom.tj.client.service.TjSystemService;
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
        // 如果是校验接口就不需要校验是否过期
        if ("/ias/system/nonce/checkAuth".equals(template.url())) {
            template.header(HttpHeaders.COOKIE, SessionManager.getSession());
            return;
        }
        TjSystemService tjSystemService = SpringContextUtils.getBean(TjSystemService.class);
        // 校验session是否过期
        Restful<Boolean> restful = tjSystemService.checkAuth();
        // 过期了就重新登录
        if (!restful.isSuccess()) {
            tjSystemService.login();
        }
        if (SessionManager.getSession() != null) {
            template.header(HttpHeaders.COOKIE, SessionManager.getSession());
        }
    }
}