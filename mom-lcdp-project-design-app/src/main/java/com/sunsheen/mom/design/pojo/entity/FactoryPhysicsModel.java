package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "factory")
@Data
public class FactoryPhysicsModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private String id;

    @Column(name = "region", columnDefinition = "json")
    private String region;

    @Column(name = "product_line", length = 255)
    private String productLine;

    @Column(name = "storage", length = 255)
    private String storage;

    @Column(name = "device", length = 255)
    private String device;

    @Column(name = "role", length = 255)
    private String role;

    @Column(name = "factory_id", length = 255)
    private String factoryId;
}
