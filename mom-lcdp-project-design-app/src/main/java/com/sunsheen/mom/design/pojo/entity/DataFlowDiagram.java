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
@Table(name = "data_flow_diagram")
public class DataFlowDiagram {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 图表内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "scene_id")
    private String sceneId;

    @Column(name = "dfd0_drawio_content")
    private String dfd0DrawioContent;

    @Column(name = "dfd1_drawio_content")
    private String dfd1DrawioContent;

}
