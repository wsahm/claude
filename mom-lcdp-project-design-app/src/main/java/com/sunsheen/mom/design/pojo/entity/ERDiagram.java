package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ER_diagram")
@Data
public class ERDiagram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "json")
    private String content;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "picture_base64", columnDefinition = "mediumtext")
    private String picture_base64;

    @Column(name = "scene_id", length = 64)
    private String sceneId;
}