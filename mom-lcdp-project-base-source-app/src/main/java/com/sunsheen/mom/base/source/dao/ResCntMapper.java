package com.sunsheen.mom.base.source.dao;

public interface ResCntMapper {
    /**
     * @return int || created at 2023/8/3 10:03
     * @author LQ
     * @Describe 根据用户获取可访问业务域的总计
     * @params [userid]
     */
    int getDomainCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问场景的总计
     * @params [userid]
     */
    int getSceneCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问场景单元的总计
     * @params [userid]
     */
    int getSceneUnitCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问对象的总计
     * @params [userid]
     */
    int getObjectCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问服务的总计
     * @params [userid]
     */
    int getServiceCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问页面组件的总计
     * @params [userid]
     */
    int getPageCompCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问页面逻辑构件的总计
     * @params [userid]
     */
    int getLogicCompCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问业务逻辑构件的总计
     * @params [userid]
     */
    int getBusLogicCompCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取服务构件的总计
     * @params [userid]
     */
    int getServCompCnt();

    /**
     * @return int || created at 2023/8/3 10:07
     * @author LQ
     * @Describe 根据用户获取可访问代码的总计
     * @params [userid]
     */
    int getDevCodeCnt();

    /**
     * 统计NPM构件总数
     *
     * @return
     */
    int getNpmCnt();

    /**
     * 统计MAVEN构件总数
     *
     * @return
     */
    int getMavenCnt();
}
