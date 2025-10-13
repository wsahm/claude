package com.sunsheen.mom.design.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskDetailDto {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private String createId;
    private String updateId;
    private String id;
    private String taskTitle;
    private String taskState;
    private Integer completionPer; // 完成百分比
    private String taskDesc;
    private String taskErrorMsg;
    private String taskAssignerId;
    private String taskExecId;
    private List<Object> preTask;
    private String projectId;
    private String projectName;
    private String moduleId;
    private String moduleName;
    private String platformId;
    private String platformName;
    private String teamId;
    private String taskNote;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime taskEndTime;
    private String taskCode;
    private String taskLevel;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime taskStartTime;
    private String parentId;
    private String taskAssignerName;
    private String taskExecName;
    private List<TaskFileDto> taskFileList; // 嵌套文件列表
    private List<Object> taskLinksList;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualCompletionTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualStartTime;
    private String taskMode;
    private String stageId;
    private String leaderName;
    private String leaderId;
    private String periodId;
    private String approvalState;
    private String riskType;
    private List<Object> subTaskList;
    private List<Object> deliverable;
    private String richText;
    private String platformUrl;
    private String incrementId;
    private String incrementName;
    private String iterateId;
    private String iterateName;
    private Integer estimatedTime;
    private String addUrl;
    private String schemaName;
    private String schemaId;
    private String errorMsg;
    private String overdue;
}