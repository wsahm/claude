package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "operation_control_view_unit")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperationControlViewUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "operation_control_view_id")
    private Integer operationControlViewId;
}