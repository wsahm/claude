package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "use_case_diagram_enterprise")
public class UseCaseDiagramEnterprise {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 图表内容
     */
    @Column(name = "diagram_content", columnDefinition = "TEXT")
    private String diagramContent;

    @Column(name = "operation_control_view_id")
    private String operationControlViewId;


}
