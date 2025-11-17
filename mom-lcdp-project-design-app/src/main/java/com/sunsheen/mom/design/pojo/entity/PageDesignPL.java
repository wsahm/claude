package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

@Data
@Entity
@Table(name = "page_design_pl")
@AllArgsConstructor
@NoArgsConstructor
public class PageDesignPL {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @Column(name = "id", length = 16)
    private String id;

    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "name")
    private String name;

    @Column(name = "item_id")
    private String itemId;

    @Column(name = "usecase_diagram_id")
    private String useCaseDiagramId;
}
