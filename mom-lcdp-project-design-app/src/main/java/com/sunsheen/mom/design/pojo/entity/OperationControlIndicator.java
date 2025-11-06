package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "operation_control_indicator")
@Data
public class OperationControlIndicator {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "name")
    private String name;
    @Column(name = "code")
    private String code;
    @Column(name = "type")
    private String type;
    @Column(name = "dimension")
    private String dimension;
    @Column(name = "attachment")
    private String attachment;
    @Column(name = "input")
    private String input;
    @Column(name = "output")
    private String output;
    @Column(name = "formula")
    private String formula;
    @Column(name = "formula_description")
    private String formulaDescription;
    @Column(name = "project_id", length = 64)
    private String projectId;
}
