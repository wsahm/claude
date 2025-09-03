package com.sunsheen.mom.design.pojo.vo;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
public class SceneUnitInfoVo {
    /**
     * 主键ID
     */
    private String id;
    /**
     * 场景单元名称
     */
    private String name;
    /**
     * 场景单元编号（关联场景表ID）
     */
    private String sceneUnitNumber;
    /**
     * 用户角色
     */
    private String userRole;
    /**
     * 描述信息
     */
    private String description;
    /**
     * 所属域
     */
    private String domain;
    /**
     * 所属种类
     */
    private String category;
    /**
     * 上游场景
     */
    private String upstreamScene;
    /**
     * 关联业务场景
     */
    private String relatedBusinessScenes;
    /**
     * 开始状态
     */
    private String startState;
    /**
     * 结束状态
     */
    private String endState;
    /**
     * 关联业务对象
     */
    private String relatedBusinessObjects;
    /**
     * 输入输出（JSON格式，方案1：用String存储）
     */
    private Object inputOutput;
    /**
     * 外部接口
     */
    private String externalInterfaces;
    /**
     * 系统设备
     */
    private String systemEquipment;
    /**
     * 场景id
     */
    private String sceneId;
    /**
     * 前置场景单元
     */
    private String predecessorSceneUnit;
    /**
     * 后置场景单元
     */
    private List<String> successorSceneUnit;
}
