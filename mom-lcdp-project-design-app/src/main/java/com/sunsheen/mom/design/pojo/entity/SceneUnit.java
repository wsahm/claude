package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "scene_unit")
@Data
public class SceneUnit {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;
    /**
     * 场景单元名称
     */
    @Column(name = "name", length = 255)
    private String name;
    /**
     * 场景单元编号（关联场景表ID）
     */
    @Column(name = "scene_unit_number")
    private String sceneUnitNumber;
    /**
     * 用户角色
     */
    @Column(name = "user_role", length = 255)
    private String userRole;
    /**
     * 描述信息
     */
    @Column(name = "description", length = 255)
    private String description;
    /**
     * 所属域
     */
    @Column(name = "domain", length = 255)
    private String domain;
    /**
     * 所属种类
     */
    @Column(name = "category", length = 255)
    private String category;
    /**
     * 上游场景
     */
    @Column(name = "upstream_scene", length = 255)
    private String upstreamScene;
    /**
     * 关联业务场景
     */
    @Column(name = "related_business_scenes", length = 255)
    private String relatedBusinessScenes;
    /**
     * 开始状态
     */
    @Column(name = "start_state", length = 255)
    private String startState;
    /**
     * 结束状态
     */
    @Column(name = "end_state", length = 255)
    private String endState;
    /**
     * 关联业务对象
     */
    @Column(name = "related_business_objects", length = 255)
    private String relatedBusinessObjects;
    /**
     * 输入输出（JSON格式 用String存储）
     */
    @Column(name = "input_output", columnDefinition = "JSON")
    private Object inputOutput;
    /**
     * 外部接口
     */
    @Column(name = "external_interfaces", length = 255)
    private String externalInterfaces;
    /**
     * 系统设备
     */
    @Column(name = "system_equipment", columnDefinition = "JSON")
    private String systemEquipment;
    /**
     * 场景id
     */
    @Column(name = "scene_id", length = 255)
    private String sceneId;

    @Column(name = "predecessor_scene_unit", columnDefinition = "JSON")
    private String predecessorSceneUnit;

    @Column(name = "successor_scene_unit", columnDefinition = "JSON")
    private String successorSceneUnit;
    /**
     * 业务用例图
     */
    @Column(name = "usecase_diagram", columnDefinition = "JSON")
    private String usecaseDiagram;
    /**
     * 场景id
     */
    @Column(name = "type_name", length = 255)
    private String typeName;
    /**
     * 场景id
     */
    @Column(name = "area_name", length = 255)
    private String areaName;

}
