package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "system_role_module_relation")
@Data
public class SystemRoleModuleRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "role_id")
    private long roleId;

    @Column(name = "module_id", length = 255)
    private String moduleId;
    @Column(name = "function_id")
    private String functionId;
}