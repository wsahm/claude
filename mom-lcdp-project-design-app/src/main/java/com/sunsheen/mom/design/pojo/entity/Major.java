package com.sunsheen.mom.design.pojo.entity;
import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "major")
@Data
public class Major {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private String id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "code", length = 255)
    private String code;

    @Column(name = "project_name", length = 255)
    private String projectName;
}