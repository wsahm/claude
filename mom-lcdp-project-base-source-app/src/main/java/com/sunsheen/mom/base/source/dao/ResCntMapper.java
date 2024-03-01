package com.sunsheen.mom.base.source.dao;

public interface ResCntMapper {
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问业务域的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:03
     *
     */
    int getDomainCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问场景的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getSceneCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问场景单元的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getSceneUnitCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问对象的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getObjectCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问服务的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getServiceCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问页面组件的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getPageCompCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问页面逻辑构件的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getLogicCompCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问业务逻辑构件的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getBusLogicCompCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取服务构件的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getServCompCnt();
    /**
     *
     * @author LQ
     * @Describe 根据用户获取可访问代码的总计
     * @params [userid]
     * @return int || created at 2023/8/3 10:07
     *
     */
    int getDevCodeCnt();

}
