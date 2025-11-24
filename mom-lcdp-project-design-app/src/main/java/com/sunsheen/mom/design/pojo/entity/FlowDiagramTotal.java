package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "flow_diagram_total")
public class FlowDiagramTotal {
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

    @Column(name = "is_need_update")
    private Integer isNeedUpdate = 0;
}
