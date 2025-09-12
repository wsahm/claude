package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "system_use_case_confirm")
public class SystemUseCaseConfirm {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 用例名称
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * 用例编码
     */
    @Column(name = "code", unique = true)
    private String code;

    /**
     * 用例描述
     */
    @Column(name = "description", length = 1000)
    private String description;

    /**
     * 场景单元ID
     */
    @Column(name = "business_use_case_id")
    private String businessUseCaseId;

    /**
     * 角色ID
     */
    @Column(name = "role")
    private String role;

    /**
     * 前置条件
     */
    @Column(name = "precondition", length = 1000)
    private String precondition;

    /**
     * 后置条件
     */
    @Column(name = "postcondition", length = 1000)
    private String postcondition;

    /**
     * 事件描述
     */
    @Column(name = "event", length = 1000)
    private String event;

    /**
     * 主要流程
     */
    @Column(name = "main", length = 2000)
    private String main;

    /**
     * 分支流程
     */
    @Column(name = "branch", length = 2000)
    private String branch;

    /**
     * 异常处理
     */
    @Column(name = "exception", length = 1000)
    private String exception;

    /**
     * 操作对象
     */
    @Column(name = "object")
    private String object;

    /**
     * 备注信息
     */
    @Column(name = "note", length = 1000)
    private String note;

    /**
     * 业务规则
     */
    @Column(name = "rule", length = 1000)
    private String rule;

    /**
     * 业务活动
     */
    @Column(name = "business_action", length = 1000)
    private String businessAction;

    @Column(name = "item_id", length = 1000)
    private String itemId;
}
