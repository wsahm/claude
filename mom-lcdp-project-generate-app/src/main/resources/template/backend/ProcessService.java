package com.sunsheen.mom.${package-name}.service;

import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;

public interface ProcessService {
    /**
     * 启动流程
     * @param dto
     */
    String launchProcess(LaunchProcessDto dto);

    /**
     * 获取流程下全部的实例
     * @param processId
     */
    Object getTaskByProcessId(String processId);

    /**
     * 通过流程实例id获取实例中的变量
     * @param taskId
     */
    Object getTaskVariableByTaskId(String taskId);
}
