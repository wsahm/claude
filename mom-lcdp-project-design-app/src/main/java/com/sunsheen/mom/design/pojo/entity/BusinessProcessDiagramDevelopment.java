package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "business_process_diagram_development")
@Data
public class BusinessProcessDiagramDevelopment {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    @Column(name = "content")
    private String content;

    @Column(name = "business_process_diagram_id")
    private Integer businessProcessDiagramId;
}
