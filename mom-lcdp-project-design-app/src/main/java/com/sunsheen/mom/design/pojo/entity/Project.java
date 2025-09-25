package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "project")
@Data
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "project_name", length = 255)
    private String projectName;

    @Column(name = "momrc_project_id", length = 255)
    private String momrcProjectId;
}
