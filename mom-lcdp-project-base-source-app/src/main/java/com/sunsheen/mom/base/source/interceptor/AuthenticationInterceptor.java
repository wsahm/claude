package com.sunsheen.mom.base.source.interceptor;

import java.io.*;
import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.api.IamApi;
import com.sunsheen.mom.base.source.pojo.DasResponse;
import com.sunsheen.mom.base.source.pojo.Result;

import cn.hutool.core.text.CharSequenceUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author Administrator
 */
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                             Object object) throws Exception {
        try {
            // 如果不是映射到方法直接通过
            if (!(object instanceof HandlerMethod handlerMethod)) {
                return true;
            }
            Method method = handlerMethod.getMethod();
            UserLoginToken userLoginToken = method.getAnnotation(UserLoginToken.class);
            // 方法上有该注解并且放弃认证
            if (userLoginToken != null && !userLoginToken.required()) {
                return true;
            }
            // 需要校验
            if (userLoginToken != null) {
                return validate(httpServletRequest, httpServletResponse);
            }
            // 获取类上注解
            Class<?> clazz = method.getDeclaringClass();
            userLoginToken = clazz.getAnnotation(UserLoginToken.class);
            if (userLoginToken == null || !userLoginToken.required()) {
                return true;
            }
            return validate(httpServletRequest, httpServletResponse);
        } catch (Exception e) {
            returnJson(httpServletResponse,
                    new Result(401, String.format("无效的token,原因：【%s】，请检查:", e.getMessage()), null));
            return false;
        }
    }

    /**
     * @param httpServletRequest
     * @param httpServletResponse
     * @return
     * @throws Exception
     */
    private boolean validate(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse)
            throws Exception {
        // 从 http 请求头中取出 token
        String token = httpServletRequest.getHeader("token");
        // 跨域请求
        String url = httpServletRequest.getHeader("Origin");
        if (CharSequenceUtil.isNotEmpty(url)) {
            httpServletResponse.setHeader("Access-Control-Allow-Origin", url);
            httpServletResponse.setHeader("Access-Control-Allow-Credentials", "true");
        }
        // 执行认证
        if (token == null) {
            log.error("token为空，请重新登录");
            returnJson(httpServletResponse, new Result(401, "token为空，请重新登录", null));
            return false;
        }
        // 验证IAM登录的token
        if (JWT.decode(token).getAudience() == null) {
            return iamAuthencate(token, httpServletResponse);
        }

        // 验证本地登录的token
        // 取消本地登录功能，使用IAM重新登录
        returnJson(httpServletResponse, new Result(401, "无效的token，请重新登录", null));
        return false;
    }

    /**
     * @param token
     * @return
     * @throws Exception
     */
    private boolean iamAuthencate(String token, HttpServletResponse httpServletResponse) throws Exception {
        IamApi iamApi = SpringContextUtil.getBean(IamApi.class);
        ResponseEntity<DasResponse<Boolean>> dasResponse = iamApi.expire(token);
        if (!dasResponse.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
            log.error("校验token发生异常");
            returnJson(httpServletResponse, new Result(HttpStatus.UNAUTHORIZED.value(), "校验token发生异常", null));
            return false;
        }
        DasResponse<Boolean> entity = dasResponse.getBody();
        if (!entity.getStatus()) {
            log.error(entity.getMsg());
            returnJson(httpServletResponse, new Result(HttpStatus.UNAUTHORIZED.value(), entity.getMsg(), null));
            return false;
        }
        boolean isAvaliable = entity.getData();
        if (isAvaliable) {
            return true;
        }
        returnJson(httpServletResponse, new Result(HttpStatus.UNAUTHORIZED.value(), "token已失效，请重新登录", null));
        return false;
    }

    private void returnJson(HttpServletResponse response, Result json) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        try (PrintWriter writer = response.getWriter()) {
            JSONObject retJson = new JSONObject();
            retJson.put("code", json.getCode());
            retJson.put("msg", json.getMsg());
            writer.write(retJson.toString());
            writer.flush();
        } catch (IOException e) {
            log.error("response error {}", e.getMessage());
        }
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o,
                           ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
                                Object o, Exception e) throws Exception {
    }
}
