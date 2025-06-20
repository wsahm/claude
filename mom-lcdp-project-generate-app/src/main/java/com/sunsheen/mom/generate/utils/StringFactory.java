package com.sunsheen.mom.generate.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 字符串拼接工厂
 * @author wensong
 */
public class StringFactory {
    /**
     * 由前端工程名获取后端工程名
     * @param projectName
     * @return
     */
    public static String getProjectBackendName(String projectName) {
        return projectName + "-backend";
    }

    /**
     * 由前端工程创建模式获取后端工程创建模式
     * @param projectMode
     * @return
     */
    public static String getProjectBackendMode(String projectMode) {
        return "backend-" + projectMode;
    }

    /**
     * 拼接数据源名称
     * @param dataName
     * @param dbName
     * @return
     */
    public static String getProjectDataSourceName(String dataName, String dbName) {
        return dataName + "-" + dbName;
    }

    /**
     * 获取项目在devops中的名称
     * @param projectName
     * @return
     */
    public static String getProjectDevopsName(String projectName) {
        return getProjectFrontName(projectName);
    }

    /**
     * 获取jenkins webhook触发url
     * @param jenkinsUrl jenkins的访问地址
     * @param token 触发作业的token
     * @return
     */
    public static String getJenkinsWebhookTriggerUrl(String jenkinsUrl, String token) {
        return jenkinsUrl + "/generic-webhook-trigger/invoke?token=" + token;
    }

    /**
     * 工程前端名称
     * @param projectName
     * @return
     */
    public static String getProjectFrontName(String projectName) {
        return projectName + "-front";
    }
    
    public static String getJavaFileName(String className) {
    	return StrUtil.upperFirst(className) + ".java";
    }
}
