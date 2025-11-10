package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "er_diagram_enterprise")
@Data
public class ERDiagramEnterprise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "json")
    private String content;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "picture_base64", columnDefinition = "mediumtext")
    private String picture_base64;

    @Column(name = "area_scene_id", length = 64)
    private String areaSceneId;
}
