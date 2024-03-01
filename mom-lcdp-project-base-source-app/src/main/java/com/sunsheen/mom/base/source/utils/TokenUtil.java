package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.entity.UserIAM;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.Map;

public class TokenUtil {
    public static String getTokenUserId() {
        //取出token
        String token = getRequest().getHeader("token");
        if (token != null && !"".equals(token)) {
            // 本地 token
            if (JWT.decode(token).getAudience() != null) {
                System.out.println(JWT.decode(token).getAudience().get(0));
                String userId = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class, true, CopyOptions.create()).getUserid();
                if (userId != null) {
                    return userId;
                }
            } else { // IAM token
                try {
                    // 创建一个HttpClient实例
                    HttpClient httpClient3 = HttpClients.createDefault();
                    // 创建一个HttpGet请求对象
                    HttpGet request3 = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/get-jwtpayload");
                    // 添加请求头参数
                    request3.setHeader("Authorization", token);
                    // 发送请求并接收响应
                    HttpResponse response3 = httpClient3.execute(request3);
                    // 获取响应实体
                    HttpEntity entity3 = response3.getEntity();
                    if (entity3 != null) {
                        // 处理响应
                        int statusCode3 = response3.getStatusLine().getStatusCode();
                        String responseBody3 = EntityUtils.toString(entity3);
                        if (statusCode3 == HttpStatus.SC_OK) {
                            JSONObject jsonObject3 = JSON.parseObject(responseBody3);
                            String id = jsonObject3.getString("id");
                            return id;
                        }
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        }
        return "";
    }
    public static User getTokenUser() {
        //取出token
        String token = getRequest().getHeader("token");
        if(token!=null&&!"".equals(token)) {
            // 本地 token
            if (JWT.decode(token).getAudience() != null) {
                User user = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class, true, CopyOptions.create());
                return user;
            } else { // IAM token
                try {
                    // 创建一个HttpClient实例
                    HttpClient httpClient3 = HttpClients.createDefault();
                    // 创建一个HttpGet请求对象
                    HttpGet request3 = new HttpGet("http://iam.das.sunsheen.cn/das-iam/external/get-jwtpayload");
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
                            JSONObject jsonObject3 = JSON.parseObject(responseBody3);
                            Map<String, Object> userMap = (Map<String, Object>) jsonObject3.get("user");
                            UserIAM userIAM = BeanUtil.mapToBean(userMap, UserIAM.class, true, CopyOptions.create());
                            User user1 = new User();
                            user1.setUserid(userIAM.getId());
                            user1.setAccount(userIAM.getAccount());
                            user1.setPassword(userIAM.getPassword());
                            user1.setUsericon(userIAM.getAvatar());
                            user1.setUsername(userIAM.getName());
                            user1.setCreateTime(userIAM.getRegister());
                            user1.setEmail(userIAM.getEmail());
                            user1.setMemberOf(new ArrayList<>());
                            return user1;
                        }
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        }
        return null;
    }

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        return requestAttributes == null ? null : requestAttributes.getRequest();
    }
}
