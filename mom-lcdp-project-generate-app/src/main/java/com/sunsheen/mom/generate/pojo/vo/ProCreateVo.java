package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

/**
 * pro端工程创建返回的实体
 */
@Data
public class ProCreateVo {

    /**
     * git仓库基础地质
     */
    private String gitBaseUrl;

    /**
     * git仓库地址
     */
    private String gitCloneUrl;

    /**
     * git仓库的用户名
     */
    private String gitUsername;

    /**
     * git仓库的密码
     */
    private String gitPassword;

}
