package com.sunsheen.mom.design.pojo.entity;
import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;


@Entity
@Table(name = "major")
@Data
public class Major {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "code", length = 255)
    private String code;

    @Column(name = "project_id", length = 255)
    private String projectId;

    @PrePersist
    public void generateCode() {
        if (this.code == null || this.code.isEmpty()) {
            this.code = "PRO." + UUID.randomUUID().toString();
        }
    }
}