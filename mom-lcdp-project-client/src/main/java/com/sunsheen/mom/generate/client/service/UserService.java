package com.sunsheen.mom.generate.client.service;

public interface UserService {
    String loginIam(String userName);

    /**
     * 免密登录接口
     *
     * @param userName
     * @return
     */
    String noSecretLogin(String userName);
}
