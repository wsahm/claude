package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "business_process_diagram")
@Data
public class BusinessProcessDiagram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private String id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "code", length = 255)
    private String code;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "process_diagram", columnDefinition = "JSON")
    private String processDiagram;

    @Column(name = "data_flow_diagram", columnDefinition = "JSON")
    private String dataFlowDiagram;

    @Column(name = "factory_id", length = 255)
    private String factoryId;
}
