package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "operation_control_view")
@Data
public class OperationControlView {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", length = 255)
    private String name;

    @Column(name = "content", columnDefinition = "JSON")
    private String content;

    @Column(name = "project_id", length = 255)
    private String projectId;
}
