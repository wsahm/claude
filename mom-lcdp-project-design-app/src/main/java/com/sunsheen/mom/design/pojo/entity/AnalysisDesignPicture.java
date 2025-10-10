package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "analysis_design_picture")
@Data
public class AnalysisDesignPicture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "type", length = 32)
    private String type;

    @Column(name = "iterm_id")
    private String itermId;

    @Column(name = "base64_data", columnDefinition = "mediumtext")
    private String base64Data;

}
