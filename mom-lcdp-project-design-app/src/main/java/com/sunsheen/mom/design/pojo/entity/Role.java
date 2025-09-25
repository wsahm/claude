package com.sunsheen.mom.design.pojo.entity;
import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(name = "role")
@Data
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "code", length = 255)
    private String code;

    @Column(name = "description", length = 255)
    private String description;

    //  类型，type=0，为业务角色；type=1，为系统角色
    @Column(name = "type")
    private Integer type;

    @Column(name = "job_responsibilities", columnDefinition = "JSON")
    private Object jobResponsibilities;
    @Column(name = "business_scope", columnDefinition = "JSON")
    private Object businessScope;
    @Column(name = "skill_requirements", columnDefinition = "JSON")
    private Object skillRequirements;
    @Column(name = "project_id", length = 255)
    private String projectId;
}