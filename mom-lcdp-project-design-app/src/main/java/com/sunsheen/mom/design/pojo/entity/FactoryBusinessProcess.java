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
@Table(name = "factory_business_process")
public class FactoryBusinessProcess {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    /**
     * 图表内容
     */
    @Column(name = "diagram_content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "name")
    private String name;

}
