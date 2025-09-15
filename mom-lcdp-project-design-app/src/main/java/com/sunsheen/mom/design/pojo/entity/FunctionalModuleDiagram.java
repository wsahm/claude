package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "flow_diagram")
public class FunctionalModuleDiagram {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;
    /**
     * 图表内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String diagramContent;

    @Column(name = "use_case_diagram_id")
    private String useCaseDiagramId;
}
