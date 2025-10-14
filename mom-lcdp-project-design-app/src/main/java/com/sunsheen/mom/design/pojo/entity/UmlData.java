package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "uml_data")
@AllArgsConstructor
@NoArgsConstructor
public class UmlData {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "name")
    private String name;
    @Column(name = "requirement_content", columnDefinition = "mediumtext")
    private String content;
    @Column(name = "design_content", columnDefinition = "mediumtext")
    private String designContent;
    @Column(name = "scene_id", length = 64)
    private String sceneId;
    @Column(name = "project_id", length = 64)
    private String projectId;
}
