package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "operation_control_unit")
@Data
public class    OperationControlUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", length = 255)
    private String name;
    @Column(name = "description", length = 255)
    private String description;
    @Column(name = "action_type", length = 255)
    private String actionType;
    @Column(name = "actors", length = 255)
    private String actors;
    @Column(name = "area", length = 255)
    private String area;
    @Column(name = "formula", length = 255)
    private String formula;
    @Column(name = "indexes", length = 255)
    private String indexes;
    @Column(name = "main_action", length = 255)
    private String mainAction;

    @Column(name = "input_objects", columnDefinition = "JSON")
    private String inputObjects;
    @Column(name = "output_objects", columnDefinition = "JSON")
    private String outputObjects;
    @Column(name = "interfaces", columnDefinition = "JSON")
    private String interfaces;

    @Column(name = "area_id")
    private Integer areaId;

    @Column(name = "business_use_case_enterprise_id")
    private Integer businessUseCaseEnterpriseId;

}
