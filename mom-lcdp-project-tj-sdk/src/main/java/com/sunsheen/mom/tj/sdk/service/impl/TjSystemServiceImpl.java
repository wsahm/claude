package com.sunsheen.mom.tj.sdk.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.RsaUtil;
import com.sunsheen.mom.common.utils.SM2Utils;
import com.sunsheen.mom.tj.sdk.api.TjApi;
import com.sunsheen.mom.tj.sdk.api.TjAuthApi;
import com.sunsheen.mom.tj.sdk.manager.SessionManager;
import com.sunsheen.mom.tj.sdk.pojo.Result;
import com.sunsheen.mom.tj.sdk.pojo.dto.LoginDto;
import com.sunsheen.mom.tj.sdk.properties.TjProperties;
import com.sunsheen.mom.tj.sdk.service.TjSystemService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class TjSystemServiceImpl implements TjSystemService {
    @Resource
    private TjProperties tjProperties;
    @Resource
    private TjAuthApi tjAuthApi;
    @Resource
    private TjApi tjApi;
    @Override
    public Restful<?> login() {
        // 获取密码加密公钥
        ResponseEntity<Result<String>> publicKeyResponse = tjAuthApi.getPublicKey();
        if (!publicKeyResponse.getStatusCode().is2xxSuccessful()) {
            log.error("获取密码加密公钥失败，请检查URL是否正确");
            return Restful.error("获取密码加密公钥失败，请检查URL是否正确");
        }
        if (Objects.isNull(publicKeyResponse.getBody()) || !publicKeyResponse.getBody().isSuccess()) {
            log.error("获取密码加密公钥失败，原因：{}", publicKeyResponse.getBody().getMsg());
            return Restful.error("获取密码加密公钥失败，原因：" + publicKeyResponse.getBody().getMsg());
        }
        String publicKey = publicKeyResponse.getBody().getData();
        // 加密密码
        String password = SM2Utils.encrypt1(publicKey, tjProperties.getPassword());
        // 调用登录接口
        ResponseEntity<Result<String>> response = tjAuthApi.login(new LoginDto(tjProperties.getUsername(), password));
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("登录失败，请检查URL是否正确");
            return Restful.error("登录失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("登录失败，原因：{}", response.getBody().getMsg());
            return Restful.error("登录失败，原因：" + response.getBody().getMsg());
        }
        // 记录 session
        SessionManager.saveSessionCookie(response.getHeaders());
        return Restful.ok("登录成功");
    }

    @Override
    public Restful<?> logout() {
        // 调用登出接口
        ResponseEntity<Result<String>> response = tjApi.logout();
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("登出失败，请检查URL是否正确");
            return Restful.error("登出失败，请检查URL是否正确");
        }
        if (Objects.isNull(response.getBody()) || !response.getBody().isSuccess()) {
            log.error("登出失败，原因：{}", response.getBody().getMsg());
            return Restful.error("登出失败，原因：" + response.getBody().getMsg());
        }
        // 将session清空
        SessionManager.setSession("");
        return Restful.ok("登出成功");
    }
}
