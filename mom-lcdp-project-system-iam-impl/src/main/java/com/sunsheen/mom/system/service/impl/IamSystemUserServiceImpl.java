package com.sunsheen.mom.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.IamLoginDto;
import com.sunsheen.mom.system.service.SystemUserService;
import com.sunsheen.mom.common.utils.JWTPayload;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class IamSystemUserServiceImpl implements SystemUserService {
    @Resource
    private IamFeignClient iamFeignClient;
    @Value("${application.jwt.secret:''}")
    private String secret;

    @Override
    public Restful<IamLoginDto> login(String account, String password) {
        String sourceId = iamFeignClient.getDefaultSourceId().getBody().getData().toString();
        ResponseEntity<DasResponse> entity = iamFeignClient.login(account, password, sourceId);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("登录失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("登录失败，" + entity.getBody().getMsg());
        }
        IamLoginDto iamLoginDto = BeanUtil.toBean(entity.getBody().getData(), IamLoginDto.class);
        return Restful.ok("登录成功", iamLoginDto);
    }

    @Override
    public Restful<?> logout(String token, String refreshToken) {
        ResponseEntity<DasResponse> entity = iamFeignClient.disabled(token, refreshToken);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("登出失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("登出失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("登出成功");
    }

    @Override
    public Restful<?> getPublicKey() {
        ResponseEntity<DasResponse> entity = iamFeignClient.getIamRsaPublicKey();
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("获取失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("获取失败，" + entity.getBody().getMsg());
        }
        String publicKey = entity.getBody().getData().toString();
        return Restful.ok("", publicKey);
    }

    @Override
    public Restful<IamLoginDto> checkToken(String token, String refreshToken) {
        ResponseEntity<DasResponse> entity = iamFeignClient.renew(token, refreshToken);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("刷新失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("刷新失败，" + entity.getBody().getMsg());
        }
        IamLoginDto iamLoginDto = BeanUtil.toBean(entity.getBody().getData(), IamLoginDto.class);
        return Restful.ok("刷新成功", iamLoginDto);
    }

    @Override
    public Restful<?> getUserInfo(String token) {
        JWTPayload jwtPayload = TokenUtil.parse(token, secret);
        String id = jwtPayload.getId();
        ResponseEntity<DasResponse> entity = iamFeignClient.getUserById(id);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("获取用户信息失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("获取用户信息失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("获取用户信息成功", entity.getBody().getData());
    }

    @Override
    public Restful<IamAccountDto> findUserByToken(String token, String refreshToken) {
        DasResponse<IamAccountDto> response = iamFeignClient.findUserByToken(token, refreshToken).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("查询用户失败");
        }
        return Restful.okWithData(response.getData());
    }
}
