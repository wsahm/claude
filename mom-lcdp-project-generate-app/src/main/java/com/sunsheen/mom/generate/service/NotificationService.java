package com.sunsheen.mom.generate.service;

/**
 * 消息通知服务
 */
public interface NotificationService {

    /**
     * 创建项目的通知
     */
    void createProject(String projectName, String projectAsName, String creator);

    /**
     * 删除项目的通知
     */
    void deleteProject(String projectName, String creator);

    /**
     * 创建场景的通知
     */
    void createScene();

    /**
     * 删除场景的通知
     */
    void deleteScene();

    /**
     * 创建场景单元的通知
     */
    void createSceneUtil();

    /**
     * 删除场景单元的通知
     */
    void deleteSceneUtil();

    /**
     * 创建页面的通知
     */
    void createPage();

    /**
     * 删除页面的通知
     */
    void deletePage();

    /**
     * 创建页面逻辑流的通知
     */
    void createPageFlow();

    /**
     * 删除页面逻辑流的通知
     */
    void deletePageFlow();
}
