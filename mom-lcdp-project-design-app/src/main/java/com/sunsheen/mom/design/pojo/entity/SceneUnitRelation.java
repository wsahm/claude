package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "scene_unit_relation")
public class SceneUnitRelation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "pre_scene_unit_id")
    private Long preSceneUnitId;

    @Column(name = "post_scene_unit_id")
    private Long postSceneUnitId;
}
