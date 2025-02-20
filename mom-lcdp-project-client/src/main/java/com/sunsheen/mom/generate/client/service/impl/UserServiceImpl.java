package com.sunsheen.mom.generate.client.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.client.pojo.dto.IamLoginDto;
import com.sunsheen.mom.generate.client.pojo.vo.IamLoginVo;
import com.sunsheen.mom.generate.client.properties.ProjectProperties;
import com.sunsheen.mom.generate.client.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final ProjectProperties projectProperties;

    public UserServiceImpl(ProjectProperties projectProperties) {
        this.projectProperties = projectProperties;
    }

    @Override
    public String loginIam(String userName) {
        //先获取秘钥
        String defaultPassword = projectProperties.getIam().getDefaultPassword();
        String publicKey = getIamPublicKey();
        String password = encrypt(publicKey, defaultPassword);

        IamLoginDto iamLoginDto = new IamLoginDto();
        iamLoginDto.setAccount(userName);
        iamLoginDto.setPassword(password);
        iamLoginDto.setAuthentication("1");
        String iamLogin = projectProperties.getIam().getUrl() + Constants.IAM_LOGIN_URL;
        String resultJson = HttpUtil.post(iamLogin, BeanUtil.beanToMap(iamLoginDto));
        DasResponse<IamLoginVo> loginResult = JSONUtil.toBean(resultJson, new TypeReference<>() {
        }, false);
        return loginResult.getData().getToken();
    }

    @Override
    public String noSecretLogin(String userName) {
        IamLoginDto iamLoginDto = new IamLoginDto();
        iamLoginDto.setAccount(userName);
        iamLoginDto.setAuthentication("1");
        String iamLogin = projectProperties.getIam().getUrl() + Constants.IAM_NO_SECRET_LOGIN_URL;
        String resultJson = HttpUtil.post(iamLogin, BeanUtil.beanToMap(iamLoginDto));
        DasResponse<IamLoginVo> loginResult = JSONUtil.toBean(resultJson, new TypeReference<>() {
        }, false);
        return loginResult.getData().getToken();
    }

    /**
     * 获取iam的公钥
     *
     * @return
     */
    private String getIamPublicKey() {
        //先获取秘钥
        String iam = projectProperties.getIam().getUrl();
        String publicKeyUrl = iam + Constants.IAM_PUBLIC_KEY_URL;
        String json = HttpUtil.get(publicKeyUrl);
        DasResponse<String> dasResponse = JSONUtil.toBean(json, DasResponse.class);
        return dasResponse.getData();
    }

    /**
     * 通过公钥加密
     *
     * @param publicKey 公钥
     * @param text      明文
     * @return 加密后的数据
     */
    public String encrypt(String publicKey, String text) {
        RSA rsa1 = new RSA(null, publicKey);
        byte[] encrypt = rsa1.encrypt(StrUtil.bytes(text, CharsetUtil.CHARSET_UTF_8), KeyType.PublicKey);
        return StrUtil.str(Base64.encode(encrypt), CharsetUtil.CHARSET_UTF_8);
    }
}
