package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import java.util.List;

@Data
@Entity
@Table(name = "business_use_case_enterprise")
public class BusinessUseCaseEnterprise {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "exception", length = 1000)
    private String exception;

    @Column(name = "operation_control_view_id")
    private Long operationControlViewId;

    @Column(name = "actors")
    private String actors;

    @Column(name = "area", length = 100)
    private String area;

    @Column(name = "action_type", length = 50)
    private String actionType;

    @Column(name = "formula", length = 1000)
    private String formula;

    @Column(name = "item_id", length = 1000)
    private String itemId;

    @Column(name = "input_objects", columnDefinition = "JSON")
    private String inputObjects;

    @Column(name = "output_objects", columnDefinition = "JSON")
    private String outputObjects;
}
