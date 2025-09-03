package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "use_case_diagram")
public class UseCaseDiagram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 图表内容
     */
    @Column(name = "diagram_content", columnDefinition = "TEXT")
    private String diagramContent;

    @Column(name = "scene_id")
    private Long sceneId;

    @Column(name = "name")
    private String name;
}
