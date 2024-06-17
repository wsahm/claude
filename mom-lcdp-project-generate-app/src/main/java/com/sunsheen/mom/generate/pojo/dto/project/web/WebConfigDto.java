/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.web;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月10日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebConfigDto {

    /**
     * 工程名
     */
    private String projectName;

    /**
     * 登录页面
     */
    private String login;

    /**
     * 主页面
     */
    private String main;

    /**
     * 页面展示形式
     */
    private String display;

    /**
     * 后端访问地址
     */
    private String serviceUrl;

    /**
     * 网关地址
     */
    private String gatewayUrl;

    /**
     * IAM地址
     */
    private String iamUrl;

}
