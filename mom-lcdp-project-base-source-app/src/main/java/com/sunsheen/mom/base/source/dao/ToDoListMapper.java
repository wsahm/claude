package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.ToDoList;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ToDoListMapper {

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.ToDoList> || created at 2023/8/3 10:14
     * @author LQ
     * @Describe 根据用户ID获取其待办事项列表
     * @params [userid]
     */
    List<ToDoList> getToDoList(@Param("initCond") String initCond, @Param("userid") String userid, @Param("status") String status);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.ToDoList> || created at 2023/8/3 10:14
     * @author LQ
     * @Describe 根据用户ID获取其完成事项列表
     * @params [userid]
     */
    List<ToDoList> getDoneList(@Param("userid") String userid);

    /**
     * @return int || created at 2023/8/28 14:13
     * @author LQ
     * @Describe 设置待办事件的状态
     * @params [status, id]
     */
    int setStatusById(@Param("status") String status, @Param("id") String id);

    /**
     * @return int || created at 2023/9/1 9:51
     * @author LQ
     * @Describe 根据待办列表删除临时库数据
     * @params [id]
     */
    int delToDoListById(@Param("id") String id);

}
