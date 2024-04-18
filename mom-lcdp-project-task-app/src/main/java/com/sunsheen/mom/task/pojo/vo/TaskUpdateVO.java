package com.sunsheen.mom.task.pojo.vo;

import lombok.Data;
/**
 * @author xiangwei
 **/
@Data
public class TaskUpdateVO {
    private String taskId;
    /**
     * 任务标题
     */
    private String taskTitle;
    /**
     * 状态（0 待接收 1 执行中，2 已完成 3异常）
     */
    private Integer taskState;
    /**
     * 进度条百分比
     */
    private Integer completionPer;
    /**
     * 任务类型id
     */
    private String taskTypeId;
    /**
     * 任务描述
     */
    private String taskDesc;

    /**
     * 任务分配人id
     */
    private String taskAssignerId;
    /**
     * 任务执行人id
     */
    private String taskExecId;
    /**
     * 任务异常信息
     */
    private String taskErrorMsg;
    
    private String taskEndTime;
}
