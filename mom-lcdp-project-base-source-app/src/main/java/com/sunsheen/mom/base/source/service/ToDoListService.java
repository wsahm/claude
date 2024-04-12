package com.sunsheen.mom.base.source.service;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.base.source.dao.ToDoListMapper;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.ToDoList;
import com.sunsheen.mom.base.source.service.system.UserPurviewService;

import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ToDoListService {
    @Resource
    private ToDoListMapper toDoListMapper;
    @Resource
    private UserPurviewService purviewService;

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.ToDoList> || created at 2023/8/3 16:24
     * @author LQ
     * @Describe 获取待办事项
     * @params [userId]
     */
    public Result getToDoList(String userId, int pageNum, int pageSize, String status) {

        try {
            String role = purviewService.getRoleStrByUserId(userId);
            String initCond = purviewService.initToDoWhereCond(role, "userid");
            //必须放在mapper调用上，PageHelper.statPage（page,pageSize）,这个配置一定要放在在你要分页的Mapper语句上
            List<ToDoList> toDoLists = toDoListMapper.getToDoList(initCond, userId, status);
            List<ToDoList> data = CollUtil.page(pageNum - 1, pageSize, toDoLists);
            // 返回最后一页
            if (CollUtil.isEmpty(data) && CollUtil.isNotEmpty(toDoLists)) {
            	int count = toDoLists.size();
            	pageNum = count / pageSize + 1;
            	data = CollUtil.page(pageNum - 1, pageSize, toDoLists);
            }
            return Result.builder().data(data).total(toDoLists.size()).build();
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.ToDoList> || created at 2023/8/3 16:24
     * @author LQ
     * @Describe 获取待办事项
     * @params [userId]
     */
    public List<ToDoList> getDoneList(String userId, int pageNum, int pageSize) {
        try {
            List<ToDoList> toDoLists = toDoListMapper.getDoneList(userId);
            return CollUtil.page(pageNum - 1, pageSize, toDoLists);
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * @return boolean || created at 2023/8/28 14:48
     * @author LQ
     * @Describe 根据ID设置待办事项的状态
     * @params [status, id]
     */
    @SneakyThrows
    public boolean setStatusById(String status, String id) {
        try {
            return toDoListMapper.setStatusById(status, id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }

    /**
     * @return boolean || created at 2023/8/28 14:48
     * @author LQ
     * @Describe 根据ID删除待办事项
     * @params [id]
     */
    @SneakyThrows
    public boolean delToDoListById(String id) {
        try {
            return toDoListMapper.delToDoListById(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
    }
}
