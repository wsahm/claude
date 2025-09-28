package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档图片实体类，对应数据库中存储的章节图片信息
 */
@Entity
@Table(name = "word_image")
@Data
public class WordImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 章节编码（如"2.4"、"4.1.1"）
     */
    @Column(name = "chapter_code", nullable = false, length = 50)
    private String chapterCode;

    /**
     * 图片名称
     */
    @Column(name = "image_name", nullable = false, length = 100)
    private String imageName;

    /**
     * 图片二进制数据
     */
    @Column(name = "image_blob", nullable = false)
    private byte[] imageBlob;

    /**
     * 图片格式（如"png"、"jpg"）
     */
    @Column(name = "image_format", nullable = false, length = 10)
    private String imageFormat;

    /**
     * 数据创建时间
     */
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 数据更新时间
     */
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    /**
     * 自动填充创建时间和更新时间
     */
    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}