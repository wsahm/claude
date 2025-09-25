package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "business_object")
@Data
public class BusinessObject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private Integer type;

    @Column(name = "description")
    private String description;
    @Column(name = "project_id")
    private String projectId;

}