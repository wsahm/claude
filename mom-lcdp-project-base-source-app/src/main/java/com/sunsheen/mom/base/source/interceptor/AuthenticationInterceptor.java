package com.sunsheen.mom.base.source.interceptor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.sunsheen.mom.base.source.annotation.PassToken;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.service.UserService;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * @author Administrator
 */
public class AuthenticationInterceptor implements HandlerInterceptor {
    @Autowired
    UserService userService;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    CommonParameterCfg parameterUtil;


    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object object) throws Exception {
        // 从 http 请求头中取出 token
        try {
            String token = httpServletRequest.getHeader("token");

//        System.out.println (String.format ("需要验证的token为%s",token));
            // 如果不是映射到方法直接通过
            if (!(object instanceof HandlerMethod)) {
                return true;
            }
            HandlerMethod handlerMethod = (HandlerMethod) object;
            Method method = handlerMethod.getMethod();
            //跨域请求
            String url = httpServletRequest.getHeader("Origin");
            if (StrUtil.isNotEmpty(url)) {
                httpServletResponse.setHeader("Access-Control-Allow-Origin", url);
                httpServletResponse.setHeader("Access-Control-Allow-Credentials", "true");
            }


            //检查是否有passtoken注释，有则跳过认证
            if (method.isAnnotationPresent(PassToken.class)) {
                PassToken passToken = method.getAnnotation(PassToken.class);
                if (passToken.required()) {
                    return true;
                }
            }
//        else{
//            if(token==null){
//                returnJson(httpServletResponse,new Result (HttpStatus.SC_UNAUTHORIZED,"请求头无Token，请检查",null));
//                return false;
//            }
//        }
            //检查有没有需要用户权限的注解
            if (method.isAnnotationPresent(UserLoginToken.class)) {
                UserLoginToken userLoginToken = method.getAnnotation(UserLoginToken.class);
                if (userLoginToken.required()) {
                    JSONObject retMap = new JSONObject();

                    // 执行认证
                    if (token == null) {
                        log.error("token为空，请重新登录");
                        returnJson(httpServletResponse, new Result(401, "token为空，请重新登录", null));
                        return false;
//                    throw new RuntimeException("无token，请重新登录");
                    }

                    // 验证IAM登录的token
                    if (JWT.decode(token).getAudience() == null) {
                        // 创建一个HttpClient实例
                        HttpClient httpClient3 = HttpClients.createDefault();
                        // 创建一个HttpGet请求对象
                        HttpGet request3 = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/jwt/expire");
                        // 添加请求头参数
                        request3.setHeader(HttpHeaders.AUTHORIZATION, token);
                        // 发送请求并接收响应
                        HttpResponse response3 = httpClient3.execute(request3);
                        // 获取响应实体
                        HttpEntity entity3 = response3.getEntity();
                        if (entity3 != null) {
                            // 处理响应
                            int statusCode3 = response3.getStatusLine().getStatusCode();
                            String responseBody3 = EntityUtils.toString(entity3);
                            if (statusCode3 == HttpStatus.SC_OK) {
                                com.alibaba.fastjson.JSONObject jsonObject3 = com.alibaba.fastjson.JSONObject.parseObject(responseBody3);
                                if (!jsonObject3.getBoolean("isAvaliable:")) {
                                    log.error("token已失效，请重新登录");
                                    returnJson(httpServletResponse, new Result(401, "token已失效，请重新登录", null));
                                    return false;
                                } else {
                                    return true;
                                }
                            } else {
                                log.error("验证IAM的token时发生错误");
                                returnJson(httpServletResponse, new Result(401, "验证IAM的token时发生错误", null));
                                return false;
                            }
                        } else {
                            log.error("验证IAM的token时发生错误");
                            returnJson(httpServletResponse, new Result(401, "验证IAM的token时发生错误", null));
                            return false;
                        }
                    }

                    // 验证本地登录的token
                    if (JWT.decode(token).getAudience().size() > 0 && (JWT.decode(token).getAudience().get(0) != null && !"".equals(JWT.decode(token).getAudience().get(0)))) {
                        // 获取 token 中的 user id
                        String userId;
                        try {
                            //获取传入的token的用户ID
                            userId = TokenUtil.getTokenUserId();
                            //根据传入的token获取账户信息
                            String account = redisTemplate.opsForValue().get(token);
                            if (StrUtil.isEmpty(account)) {
                                log.error("token已失效，请重新登录");
                                returnJson(httpServletResponse, new Result(401, "token已失效，请重新登录", null));
                                return false;
                            }
                            //获取初始生成token的时间
                            long tokenBirthTime = Long.valueOf(redisTemplate.opsForValue().get(token + account));

                            //判断时间是否已经过期
                            if ((System.currentTimeMillis() - tokenBirthTime) / 1000 <= parameterUtil.getExpireTime()) {
                                //根据原token获取用户信息
                                User user = TokenUtil.getTokenUser();
                                long nowTokenTime = System.currentTimeMillis();

                                //重置redis上的过期时间
                                redisTemplate.expire(account, Duration.ofSeconds(parameterUtil.getExpireTime()));
                                redisTemplate.expire(token, Duration.ofSeconds(parameterUtil.getExpireTime()));
                                redisTemplate.opsForValue().set(token + account, String.valueOf(nowTokenTime));

                                //未过期重置活跃时间
                                Date start = new Date();
                                //过期时间
                                long loginOutTime = nowTokenTime + parameterUtil.getExpireTime();
                                Date end = new Date(loginOutTime);
                                //重置本地服务器上的token
                                token = JWT.create().withAudience(JSON.toJSONString(user)).withIssuedAt(start).withExpiresAt(end)
                                        .sign(Algorithm.HMAC256(user.getPassword()));

                            } else {
                                log.error("token 已超时{}秒", ((System.currentTimeMillis() - tokenBirthTime) / 1000 - parameterUtil.getExpireTime()));
                                returnJson(httpServletResponse, new Result(401, "token已失效", null));
                                return false;
                            }
                            User user = (User) userService.findByUserID(userId);
                            if (user == null) {
                                log.error("用户不存在，请重新登录");
                                returnJson(httpServletResponse, new Result(500, "用户不存在，请重新登录", null));
                                return false;
                            }
                            // 验证 token
                            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(user.getPassword())).build();
                            jwtVerifier.verify(token);
                        } catch (Exception j) {
                            log.error("无效的token，请重新登录", j);
                            returnJson(httpServletResponse, new Result(401, "无效的token，请重新登录", null));
                            return false;
                        }
                    } else {
                        log.error("无效的token，请重新登录");
                        returnJson(httpServletResponse, new Result(401, "无效的token，请重新登录", null));
                        return false;
                    }
                }
            }
        } catch (Exception e) {
            returnJson(httpServletResponse, new Result(401, String.format("无效的token,原因：【%s】，请检查:", e.getMessage()), null));
        }
        return true;
    }

    /**
     * @Author: LQ
     * @Description: 拦截前端传过来的参数
     * @DateTime: 2022/8/19 11:21
     **/
    private JSONObject getParams(HttpServletRequest request) {
        Map ParameterMap = request.getParameterMap();
        JSONObject reqMap = new JSONObject();
        Set<Map.Entry<String, String[]>> entry = ParameterMap.entrySet();
        Iterator<Map.Entry<String, String[]>> it = entry.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String[]> me = it.next();
            String key = me.getKey();
            String value = me.getValue()[0];
            reqMap.put(key, value);
        }
        return reqMap;
    }

    public static String getBodyString(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        ServletInputStream inputStream = null;
        BufferedReader reader = null;
        try {
            inputStream = request.getInputStream();
            reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String line = "";
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return sb.toString();
    }

    public static JSONObject getBodyMap(HttpServletRequest request) {
        String bodyString = getBodyString(request);
        if (StrUtil.isNotEmpty(bodyString)) {
            return JSON.parseObject(bodyString);
        }
        return new JSONObject();
    }

    private void returnJson(HttpServletResponse response, Result json) throws Exception {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        try {
            JSONObject retJson = new JSONObject();
            retJson.put("code", json.getCode());
            retJson.put("msg", json.getMsg());
            writer = response.getWriter();
            writer.write(retJson.toString());
            writer.flush();
        } catch (IOException e) {
            log.error("response error {}", e.getMessage());
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest,
                           HttpServletResponse httpServletResponse,
                           Object o, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest,
                                HttpServletResponse httpServletResponse,
                                Object o, Exception e) throws Exception {
    }
}
