package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "page_design_picture")
@Data
public class PageDesignPicture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type")
    private String type;

    @Column(name = "picture_base64", columnDefinition = "mediumtext")
    private String picture_base64;

    @Column(name = "directory_id")
    private String directory_id;   // 下划线命名



}