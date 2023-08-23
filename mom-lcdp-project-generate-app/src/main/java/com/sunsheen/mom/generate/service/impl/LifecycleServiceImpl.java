package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.CmdUtil;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.LifecycleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

@Service
public class LifecycleServiceImpl implements LifecycleService {

    private static final Logger logger = LoggerFactory.getLogger(LifecycleServiceImpl.class);

    private final static String PROJECT_TYPE_JAVA = "java";
    private final static String PROJECT_TYPE_REACT = "react";
    private final static String PROJECT_BUILD_WEB = "web";

    private final GlobalProperties globalProperties;

    public LifecycleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }


    @Override
    public Restful build(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return buildJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return buildReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return buildWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目编译").build();
        }
    }

    @Override
    public Restful mvnPackage(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return packageJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return packageReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return packageWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目打包").build();
        }
    }

    @Override
    public Restful packageDown(String projectName) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("功能未开发").build();
    }

    @Override
    public Restful clear(String projectName, String projectType) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        if (PROJECT_TYPE_JAVA.equals(projectType)) {
            return clearJavaProject(project.getAbsolutePath());
        } else if (PROJECT_TYPE_REACT.equals(projectType)) {
            return clearReactProject(project.getAbsolutePath());
        } else if (PROJECT_BUILD_WEB.equals(projectType)) {
            return clearWebProject(project.getAbsolutePath());
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("不支持" + projectType + "类型的项目编译").build();
        }
    }

    /**
     * 打包整体项目(包含java和前端)
     */
    private Restful packageWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean", "package"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("打包成功").data(result).build();
    }

    /**
     * 打包react项目
     */
    private Restful packageReactProject(String projectPath) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("功能未开发").build();
    }

    /**
     * 打包java项目
     */
    private Restful packageJavaProject(String projectPath) {
        //目前打包java和web是一样的
        return packageWebProject(projectPath);
    }

    /**
     * 清理web项目(含盖java和前端)
     */
    private Restful clearWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("清理成功").data(result).build();
    }

    /**
     * 清理react项目
     */
    private Restful clearReactProject(String projectPath) {
        //目前web打包和react打包没有区别.
        return clearWebProject(projectPath);
    }

    /**
     * 清理java项目
     */
    private Restful clearJavaProject(String projectPath) {
        //目前web打包和java打包没有区别.
        return clearWebProject(projectPath);
    }

    /**
     * 编译web项目(含盖java和前端)
     */
    private Restful buildWebProject(String projectPath) {
        String[] cmdArray = {"mvn", "clean", "compile"};
        String result = CmdUtil.cmdByFolder(cmdArray, projectPath);
        return Restful.builder().msg("编译成功").data(result).build();
    }

    /**
     * 编译react项目
     */
    private Restful buildReactProject(String projectPath) {
        //目前web打包和react打包没有区别.
        return buildWebProject(projectPath);
    }

    /**
     * 编译java项目
     */
    private Restful buildJavaProject(String projectPath) {
        //目前web打包和java打包没有区别.
        return buildWebProject(projectPath);
    }

}
