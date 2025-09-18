package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

@Data
public class FunctionViewInfo {
    @Column(name = "id", length = 16)
    private String id;

    @Column(name = "functionDescript", columnDefinition = "TEXT")
    private String functionDescript;

    @Column(name = "use_case_diagram_id")
    private String interactiveDescript;

    @Column
    private String microServiceName;

    @Column
    private String backServiceName;

    @Column
    private String entityNames;
}
