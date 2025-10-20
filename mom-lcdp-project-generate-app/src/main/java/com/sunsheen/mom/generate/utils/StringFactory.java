package com.sunsheen.mom.generate.utils;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;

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
        ProjectTypeEnums projectType = ProjectUtil.getProjectType(projectName);
        return projectType.getBackDirName(projectName);
    }

    public static String getProjectBackendName(String projectName, String type) {
        ProjectTypeEnums typeEnums = ProjectTypeEnums.fromCode(type);
        return typeEnums.getBackDirName(projectName);
    }
    public static String getProjectBackendName(String projectName, ProjectTypeEnums type) {
        return type.getBackDirName(projectName);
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
        ProjectTypeEnums projectType = ProjectUtil.getProjectType(projectName);
        return projectType.getFrontDirName(projectName);
    }

    public static String getProjectFrontName(String projectName, String type) {
        ProjectTypeEnums typeEnums = ProjectTypeEnums.fromCode(type);
        return typeEnums.getFrontDirName(projectName);
    }
    public static String getProjectFrontName(String projectName, ProjectTypeEnums type) {
        return type.getFrontDirName(projectName);
    }
    
    public static String getJavaFileName(String className) {
    	return StrUtil.upperFirst(className) + ".java";
    }

    /**
     * 随机生成类名
     * @return
     */
    public static String getRandomClassName(String suffix) {
        return "Mom" + suffix + RandomUtil.randomString(ProjectConstants.LOWERCASE_LETTER_26, 6) + System.currentTimeMillis();
    }

    /**
     * 随机生成表名
     * @param dm
     * @return
     */
    public static String getRandomTableName(String dm) {
        return "Mom_" + dm + "_" + RandomUtil.randomString(ProjectConstants.LOWERCASE_LETTER_26, 6) + "_" + System.currentTimeMillis();
    }

    /**
     * 获取前端工程容器名称
     * @param projectName
     * @return
     */
    public static String getProjectFrontContainer(String projectName) {
        return getProjectFrontName(projectName).toLowerCase().replace("_", "-") + "-container";
    }
    /**
     * 获取后端工程容器名称
     * @param projectName
     * @return
     */
    public static String getProjectBackendContainer(String projectName) {
        return getProjectBackendName(projectName).toLowerCase().replace("_", "-") + "-container";
    }
}
