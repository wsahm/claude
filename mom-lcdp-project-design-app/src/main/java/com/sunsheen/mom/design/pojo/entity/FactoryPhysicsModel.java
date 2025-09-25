package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "factory_physics_model")
@Data
public class FactoryPhysicsModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private String id;

    @Column(name = "region", columnDefinition = "JSON")
    private String region;

    @Column(name = "product_line", columnDefinition = "JSON")
    private String productLine;

    @Column(name = "storage", columnDefinition = "JSON")
    private String storage;

    @Column(name = "device", columnDefinition = "JSON")
    private String device;

    @Column(name = "role", columnDefinition = "JSON")
    private String role;

    @Column(name = "factory_id")
    private String factoryId;
}
