package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "data_flow_diagram_factory")
public class DataFlowDiagramFactory {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;
    /**
     * dfd0图表内容
     */
    @Column(name = "dfd0_content", columnDefinition = "TEXT")
    private String dfd0Content;

    /**
     * dfd1图表内容
     */
    @Column(name = "dfd1_content", columnDefinition = "TEXT")
    private String dfd1Content;

    @Column(name = "factory_id")
    private String factoryId;
}
