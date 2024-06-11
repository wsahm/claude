package com.sunsheen.mom.task.pojo.entity;

import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import lombok.Data;

@Data
public class TaskInfo {
    private String taskId;
    private String taskTitle;
    private Integer taskState;
    private String taskStateName;
    private Integer completionPer;
    private String taskTypeId;
    private String taskTypeName;
    private String taskDesc;
    private String taskErrorMsg;
    private String createTime;
    private String taskAssignerId;
    private String taskExecId;
    private String taskEndTime;
    private String projectId;
    private String taskCode;
    private Integer taskLevel;
    private String storyId;
    private String taskStartTime;
    private String createAccount;
    private String taskParentId;
    private String createName;
    private String taskAssignerName;
    private String taskExecName;
    private final TableNameEnum tableName = TableNameEnum.TASK;
}
