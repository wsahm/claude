package com.sunsheen.mom.design.pojo.entity;
import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "factory")
@Data
public class Factory {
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

    @Column(name = "physical_model", length = 255)
    private String physicalModel;

    @Column(name = "major_id", length = 255)
    private String majorId;
}