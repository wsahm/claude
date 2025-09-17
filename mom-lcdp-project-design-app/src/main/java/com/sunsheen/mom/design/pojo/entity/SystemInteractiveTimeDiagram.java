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
@Table(name = "system_interactive_time_diagram")
public class SystemInteractiveTimeDiagram {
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

    /**
     * 类型
     */
    @Column(name = "type")
    private String type;

    @Column(name = "system_use_case_id")
    private String systemUseCaseId;
}
