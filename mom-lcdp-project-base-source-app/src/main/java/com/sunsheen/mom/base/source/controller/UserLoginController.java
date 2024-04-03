package com.sunsheen.mom.base.source.controller;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.entity.UserIAM;
import com.sunsheen.mom.base.source.service.TokenService;
import com.sunsheen.mom.base.source.service.UserService;
import com.sunsheen.mom.base.source.utils.MD5;
import com.sunsheen.mom.base.source.utils.RSAHelper;
import com.sunsheen.mom.base.source.utils.RequestToMap;
import com.sunsheen.mom.base.source.utils.Result;
import com.sunsheen.mom.base.source.utils.RetInfo;
import com.sunsheen.mom.base.source.utils.TokenUtil;

import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/user")
public class UserLoginController {

    @Autowired
    private UserService userService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private CommonParameterCfg commonParameterUtil;

    MD5 md5 = new MD5();


    /**
     * @Author: LQ
     * @Description: 登录
     * @DateTime: 2022/7/19 10:24
     * @Params: [user, loginFrom]
     * @return: java.lang.Object
     **/
    @UserLoginToken(required = false)
    @RequestMapping(value = "/login")
    public Object login(@RequestParam("loginFrom") String loginFrom, User user) throws URISyntaxException {
        JSONObject jsonObject = new JSONObject();
        if (loginFrom.equals("IAM")) {
            // IAM加密
            // 创建一个HttpClient实例
            HttpClient httpClient1 = HttpClients.createDefault();
            URIBuilder uriBuilder1 = new URIBuilder("http://iam.das.sunsheen.cn/das-iam/system/public-key");
            String urlWithParams1 = uriBuilder1.build().toString();
            // 创建一个HttpGet请求对象
            HttpGet request1 = new HttpGet(urlWithParams1);
            try {
                // 发送请求并接收响应
                HttpResponse response1 = httpClient1.execute(request1);
                // 获取响应实体
                HttpEntity entity1 = response1.getEntity();
                if (entity1 != null) {
                    // 处理响应
                    int statusCode1 = response1.getStatusLine().getStatusCode();
                    String responseBody1 = EntityUtils.toString(entity1);
                    if (statusCode1 == 200) {
                        String password2 = RSAHelper.encrypt(responseBody1, user.getOrgpassword());
                        // 创建一个HttpClient实例
                        HttpClient httpClient2 = HttpClients.createDefault();
                        // 创建一个HttpPost请求对象
                        HttpPost request2 = new HttpPost("http://iam.das.sunsheen.cn/das-iam/sso/login");
                        // 设置请求参数
                        List<NameValuePair> params = new ArrayList<>();
                        params.add(new BasicNameValuePair("account", user.getAccount()));
                        params.add(new BasicNameValuePair("password", password2));
                        request2.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
                        // 发送请求并接收响应
                        HttpResponse response2 = httpClient2.execute(request2);
                        // 获取响应实体
                        HttpEntity entity2 = response2.getEntity();
                        if (entity2 != null) {
                            // 处理响应
                            int statusCode2 = response2.getStatusLine().getStatusCode();
                            String responseBody2 = EntityUtils.toString(entity2);
                            if (statusCode2 == 200) {
                                JSONObject jsonObject1 = JSON.parseObject(responseBody2);
                                boolean status = jsonObject1.getBoolean("status");
                                if (status) {
                                    String token = jsonObject1.getString("data");
                                    jsonObject.put("token", token);
                                    // 获取userIAM
                                    // 创建一个HttpClient实例
                                    HttpClient httpClient3 = HttpClients.createDefault();
                                    URIBuilder uriBuilder3 = new URIBuilder("http://iam.das.sunsheen.cn/das-iam/external/user?account=" + user.getAccount());
                                    String urlWithParams3 = uriBuilder3.build().toString();
                                    // 创建一个HttpGet请求对象
                                    HttpGet request3 = new HttpGet(urlWithParams3);
                                    // 发送请求并接收响应
                                    HttpResponse response3 = httpClient3.execute(request3);
                                    // 获取响应实体
                                    HttpEntity entity3 = response3.getEntity();
                                    if (entity3 != null) {
                                        // 处理响应
                                        int statusCode3 = response3.getStatusLine().getStatusCode();
                                        String responseBody3 = EntityUtils.toString(entity3);
                                        if (statusCode3 == 200) {
                                            com.alibaba.fastjson.JSONObject jsonObject3 = com.alibaba.fastjson.JSONObject.parseObject(responseBody3);
                                            UserIAM userIAM = jsonObject3.toJavaObject(UserIAM.class);
                                            User user1 = new User();
                                            user1.setAccount(userIAM.getAccount());
                                            user1.setCreateTime(userIAM.getRegister());
                                            user1.setEmail(userIAM.getEmail());
                                            user1.setMemberOf(new ArrayList<>());
                                            user1.setUsericon(userIAM.getAvatar());
                                            user1.setUsername(userIAM.getName());
                                            user1.setUserid(userIAM.getId());
                                            jsonObject.put("user", user1);
                                            return new Result(200, "IAM登录成功", jsonObject);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                return new Result(500, "IAM登录失败，与IAM连接异常", e.getMessage());
            }
            return new Result(500, "IAM登录失败", null);
        } else if (loginFrom.equals("local")) {
            User userForLogin = userService.findByAccount(user);
            if (userForLogin == null) {
                return new Result(500, "本地登录失败，账号不存在", null);
            }
            System.out.println(userForLogin.getPassword() + "========" + md5.getMD5ofStr(user.getPassword()));
            if (!userForLogin.getPassword().equals(md5.getMD5ofStr(user.getPassword()))) {
                return new Result(500, "本地登录失败，密码错误", null);
            } else {
                String token = tokenService.getToken(userForLogin);
                //绑定账号和token(单向)
                redisTemplate.opsForValue().set(user.getAccount(), token);
                redisTemplate.expire(user.getAccount(), commonParameterUtil.getExpireTime(), TimeUnit.SECONDS);
                //绑定token和账号（单向）
                redisTemplate.opsForValue().set(token, user.getAccount());
                redisTemplate.expire(token, commonParameterUtil.getExpireTime(), TimeUnit.SECONDS);
                //设置比对时间
                Long currentTime = System.currentTimeMillis();
                redisTemplate.opsForValue().set(token + user.getAccount(), currentTime.toString());
                jsonObject.put("token", token);


                jsonObject.put("user", userForLogin);

                return new Result(200, "本地登录成功", jsonObject);
            }
        } else {
            return new Result(500, "登录方式不存在", null);
        }
    }

    /**
     * @Author: LQ
     * @Description: 登出
     * @DateTime: 2022/7/19 10:24
     * @Params: [user, response]
     * @return: java.lang.Object
     **/
    @RequestMapping(value = "/loginOut")
    public Object loginOut(HttpServletRequest request) {
        String token = request.getHeader("token");
        User user = TokenUtil.getTokenUser();
        System.out.println(token);

        redisTemplate.opsForValue().getOperations().delete(token);
//        redisTemplate.opsForValue().getOperations().delete(user.getAccount());
        redisTemplate.opsForValue().getOperations().delete(token + user.getAccount());
        return new Result(200, "注销成功", null);
    }


    /**
     * @Author: LQ
     * @Description: 该请求需要验证token才能访问
     * @DateTime: 2022/7/19 10:23
     * @Params: []
     * @return: java.lang.Object
     **/
    @UserLoginToken
    @RequestMapping(value = "/getMessage")
    public Object getMessage() {
        Map jsonObject = new HashMap<>();
        System.out.println(TokenUtil.getTokenUserId());
        User user = userService.findByUserID(TokenUtil.getTokenUserId());
        if (user == null || user.equals("null")) {
            return new Result(500, "获取信息失败，验证不通过", null);
        }
        return new Result(200, "登录成功", user);
    }

    /**
     * @Author: LQ
     * @Description: 根据用户名称过滤用户列表
     * @DateTime: 2022/7/6 11:57
     * @Params: [request]
     * @return: java.lang.Object
     **/
    @UserLoginToken
    @RequestMapping(value = "/getUserList")
    public Object getUserList(HttpServletRequest request) {
        Map param = RequestToMap.request2Json(request);
        List<User> users = userService.getUserList(param);
        return new Result(200, "查询成功", users);
    }

    /**
     * @Author: LQ
     * @Description: 根据用户名称过滤用户列表
     * @DateTime: 2022/7/6 11:57
     * @Params: [request]
     * @return: java.lang.Object
     **/
    @UserLoginToken
    @RequestMapping(value = "/getUserListByProject")
    public Object getUserList(@RequestBody JSONObject jsonObject) {
        List<User> users = userService.getUserList(jsonObject);
        return new Result(200, "查询成功", users);
    }

    /**
     * @Author: LQ
     * @Description: 根据项目获取项目组成员信息列表
     * @DateTime: 2022/7/28 10:32
     * @Params: [param]
     * @return: java.lang.Object
     **/
    @UserLoginToken
    @RequestMapping(value = "/getMembers")
    public Object getMembersByProjContro(@RequestBody JSONObject param) {
        Result result = new Result(200, "查询成功", null);
        try {
            result.setData(userService.getMembersByProjService(param));
        } catch (TransactionalException e) {
            result.setCode(500);
            result.setMsg(e.getMessage());
        }
        return result;
    }


    /**
     * @Author: LQ
     * @Description: 生成验证码图片
     * @DateTime: 2022/7/19 10:23
     * @Params: [request, response]
     * @return: java.lang.Object
     **/
    @RequestMapping(value = "/IdentifyingCode", method = RequestMethod.GET)
    public Object getIdentifyingCode(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String url = request.getHeader("Origin");
        if (!StrUtil.isEmpty(url)) {
            response.setHeader("Access-Control-Allow-Origin", url);
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }

        Map retMap = new HashMap<>();
        byte[] captcha = null;
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        try {
            retMap.put(RetInfo.RETMSG, RetInfo.RETSUCCESS);
            // 将生成的验证码保存在session中
            String createText = new DefaultKaptcha().createText();
            System.out.println("checkCode:  " + createText);
//            System.out.println("SESSIONID1+++++++++++++"+request.getSession().getId());
//            request.getSession().setAttribute("IdentifyingCode", createText);
            String token = tokenService.commonToken(createText);
            retMap.put("token", token);
            BufferedImage bi = new DefaultKaptcha().createImage(createText);
            ImageIO.write(bi, "jpg", out);
        } catch (Exception e) {
            retMap.put("retInfo", RetInfo.FAILMSG);
            retMap.put("retCode", RetInfo.FAILCODE);
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return "验证码生成错误";
        }

        Base64Encoder base64Encoder = new Base64Encoder();
        String base64 = base64Encoder.encode(out.toByteArray());
        String captchaBase64 = "data:image/jpeg;base64," + base64.replaceAll("\r\n", "");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/jpeg");
        retMap.put("captchaBase64", captchaBase64);
        return retMap;
//        ServletOutputStream sout = response.getOutputStream();
//        sout.write(captchaBase64);
//        sout.flush();
//        sout.close();
    }


    /**
     * @Author: LQ
     * @Description: 验证验证码
     * @DateTime: 2022/7/19 10:24
     * @Params: [request, response]
     * @return: com.alibaba.fastjson.JSONObject
     **/
    @RequestMapping(value = "/checkIdentifyingCode", method = RequestMethod.GET)
    public JSONObject imgvrifyControllerDefaultKaptcha(HttpServletRequest request, HttpServletResponse response) {
        String url = request.getHeader("Origin");
        if (!StrUtil.isEmpty(url)) {
            response.setHeader("Access-Control-Allow-Origin", url);
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }
        JSONObject jsonObject = new JSONObject();
        String rightCode = TokenUtil.getTokenUserId();
//        String rightCode = (String) request.getSession().getAttribute("IdentifyingCode");
        String tryCode = request.getParameter("inputCode");
        System.out.println("IdentifyingCode:" + rightCode + " ———— inputCode:" + tryCode);
//        System.out.println("IdentifyingCodeSESSIONID:" + request.getSession().getId() + " ———— inputCode:" + tryCode);
        if (!rightCode.equals(tryCode)) {
            jsonObject.put(RetInfo.RETMSG, RetInfo.RETSUCCESS);
            jsonObject.put("checkInfo", "wrong");
        } else {
            jsonObject.put(RetInfo.RETMSG, RetInfo.RETSUCCESS);
            jsonObject.put("checkInfo", "right");
        }
        return jsonObject;
    }
}
