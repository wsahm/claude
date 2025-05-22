package com.sunsheen.mom.generate.utils;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.pojo.enums.MrcSceneTypeEnums;

import java.io.File;

/**
 * 路径构建工厂
 * @author wensong
 */
public class PathFactory {
    /**
     * 获取前端页面根目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getWebProjectWorkPath(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName)
                + File.separator + "src" + File.separator + "main" + File.separator + "web";
    }
    /**
     * 存放页面文件夹路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @return
     */
    public static String getWebProjectPageParentPath(String rootPath, String projectName, String pageName) {
        return getWebProjectWorkPath(rootPath, projectName) + File.separator + "src" + File.separator + "page" + File.separator + pageName;
    }
    /**
     * 存放页面文件路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @return
     */
    public static String getWebProjectPagePath(String rootPath, String projectName, String pageName) {
        return getWebProjectPageParentPath(rootPath, projectName, pageName) + File.separator + "index.vue";
    }

    /**
     * 存放页面扩展文件路径
     * @param rootPath
     * @param projectName
     * @param pageName
     * @param extendName
     * @return
     */
    public static String getWebProjectPageExtendPath(String rootPath, String projectName, String pageName, String extendName) {
        return getWebProjectPageParentPath(rootPath, projectName, pageName) + File.separator + extendName;
    }

    /**
     * 获取前端工程中的菜单配置文件路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getWebProjectPageMenuConfigPath(String rootPath, String projectName) {
        return getWebProjectWorkPath(rootPath, projectName) + File.separator + "public" + File.separator + "demo" + File.separator + "menu.json";
    }

    /**
     * 获取前端工程中的菜单项相对路径
     * @param pageName
     * @return
     */
    public static String getWebProjectPageMenuItemConfigPath(String pageName) {
        return "page/" + pageName + "/index.vue";
    }

    /**
     * 前端页面访问的url
     * @param url
     * @param projectName
     * @param route
     * @return
     */
    public static String getWebProjectUrl(String url, String projectName, String route) {
        return url + "/" + StringFactory.getProjectFrontName(projectName) + "/#/" + route;
    }

    /**
     * 页面信息文件路径
     * @param rootPath
     * @param projectName
     * @param belong 父级code
     * @param code 页面code
     * @return
     */
    public static String getWebProjectPageInfoPath(String rootPath, String projectName, String belong, String code) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName) + File.separator +
                ProjectConstants.BIZ_PARENT_UNIT + File.separator + belong +
                File.separator + code + File.separator + code + Constants.SUFFIX_PAGE_INFO;
    }

    /**
     * 获取项目工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectFrontWork(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectFrontName(projectName);
    }

    /**
     * 获取项目后端工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectBackendWork(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectBackendName(projectName);
    }
    
    public static String getProjectBackendCodePath(String rootPath, String projectName) {
        return rootPath + File.separator + projectName + "-backend" + File.separator + "src/main/java";
    }
    
    public static String getProjectBackendPomFile(String rootPath, String projectName) {
        return getProjectBackendWork(rootPath, projectName) + File.separator + "pom.xml";
    }
    
    public static String getProjectBackendCodeFilePath(String rootPath, String projectName, String className) {
    	String javaFileName = StrUtil.upperFirst(className) + ".java";
		String packageName = "com.sunsheen." + projectName + ".component." + className;
		String packagePath = packageName.replace(".", File.separator);
		return getProjectBackendCodePath(rootPath, projectName) + File.separator + packagePath + File.separator + javaFileName;
    }
    
    /**
     * 获取项目后端配置文件路径
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectBackendConfigPath(String rootPath, String projectName) {
        return getProjectWorkPath(rootPath, projectName) + File.separator + StringFactory.getProjectBackendName(projectName) + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "application.yml";
    }

    /**
     * 获取项目工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectWorkPath(String rootPath, String projectName) {
        return rootPath + File.separator + projectName + File.separator;
    }

    /**
     * 获取项目工厂工作目录
     * @param rootPath
     * @param projectName
     * @return
     */
    public static String getProjectFactoryWork(String rootPath, String projectName) {
        return getProjectWork(rootPath, projectName) + File.separator + ProjectConstants.BASE_PARENT_FOLDER + ProjectConstants.BIZ + File.separator + ProjectConstants.FACTORY;
    }

    /**
     * 获取工厂模型中对于类型文件的存放路径
     * @param rootPath
     * @param projectName
     * @param code
     * @param type
     * @return
     */
    public static String getProjectFactoryFilePath(String rootPath, String projectName, String code, MrcSceneTypeEnums type) {
        return getProjectFactoryWork(rootPath, projectName) + File.separator + type.getDirName() + File.separator + code + File.separator + code + type.getFileSuffix();
    }
}
