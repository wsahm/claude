package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.util.Date;

@Entity
@Table(name = "factory_view_unit")
@Data
public class FactoryViewUnit {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    @Column(name = "view_unit_name")
    private String viewUnitName;

    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "update_time")
    private Date updateTime;

    @Column(name = "create_id")
    private Long createId;

    @Column(name = "update_id")
    private Long updateId;

    private String description;

    @Column(name = "index_id")
    private Long indexId;

    @Column(name = "index_name")
    private String indexName;

    private String code;

    @Column(name = "area_name")
    private String areaName;

    @Column(name = "area_id")
    private Long areaId;

    @Column(name = "activity_type")
    private String activityType;

    @Column(name = "user_roles")
    private String userRoles;

    @Column(name = "user_role_id")
    private Long userRoleId;

    @Column(name = "view_unit_activity")
    private String viewUnitActivity;

    @Column(name = "view_id")
    private Long viewId;

    @Column(name = "data_type")
    private String dataType;

    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "relevancy_view_id")
    private Long relevancyViewId;

    @Column(name = "relevancy_view_description")
    private String relevancyViewDescription;

    @Column(name = "formula")
    private String formula;
}
