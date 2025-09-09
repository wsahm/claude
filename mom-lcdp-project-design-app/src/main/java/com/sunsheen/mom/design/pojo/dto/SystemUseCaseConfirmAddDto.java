package com.sunsheen.mom.design.pojo.dto;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Data
public class SystemUseCaseConfirmAddDto {
    /**
     * 用例名称
     */
    private String name;

    /**
     * 用例编码
     */
    private String code;

    /**
     * 用例描述
     */
    private String description;

    /**
     * 业务用例ID
     */
    private String businessUseCaseId;

    /**
     * 角色ID
     */
    private String role;

    /**
     * 前置条件
     */
    private String precondition;

    /**
     * 事件描述
     */
    private String event;

    /**
     * 主要流程
     */
    private String main;

    /**
     * 分支流程
     */
    private String branch;

    /**
     * 异常处理
     */
    private String exception;

    /**
     * 操作对象
     */
    private String object;

    /**
     * 备注信息
     */
    private String note;

    /**
     * 业务规则
     */
    private String rule;

    /**
     * 业务活动
     */
    private String businessAction;

    /**
     * 元素Id
     */
    private String itemId;
}
