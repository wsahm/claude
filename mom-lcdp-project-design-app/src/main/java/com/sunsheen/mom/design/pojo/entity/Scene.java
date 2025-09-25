package com.sunsheen.mom.design.pojo.entity;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "scene")
@Data
public class Scene{
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;
    /**
     * 场景名称
     */
    @Column(name = "name", length = 255, nullable = false)
    private String name;
    /**
     * 场景编码（唯一标识）
     */
    @Column(name = "code", length = 255, unique = true)
    private String code;
    /**
     * 场景描述
     */
    @Column(name = "description", length = 255)
    private String description;
    /**
     * 业务主对象（场景关联的核心业务实体）
     */
    @Column(name = "business_master_object", length = 255)
    private String businessMasterObject;
    /**
     * 业务规则
     */
    @Column(name = "business_rules", length = 255)
    private String businessRules;
    /**
     * 主业务对象
     */
    @Column(name = "main_object", length = 255)
    private String  mainObject;
    /**
     * 其他业务对象
     */
    @Column(name = "other_objects", length = 255)
    private String otherObjects;
    /**
     * 业务域名称
     */
    @Column(name = "business_area_name", length = 255)
    private String businessAreaName;
    /**
     * 其他业务对象
     */
    @Column(name = "flow_chart")
    private String flowChart;
    /**
     * 状态图
     */
    @Column(name = "state_diagram", columnDefinition = "JSON")
    private String stateDiagram;
    /**
     * 活动图
     */
    @Column(name = "activity_diagram", columnDefinition = "JSON")
    private String activityDiagram;

    @Column(name = "factory_id")
    private String factoryId;
}
