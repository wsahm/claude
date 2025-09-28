package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档章节内容实体类，存储需要新增的章节内容
 */
@Entity
@Table(name = "word_section_content")
@Data
public class WordSectionContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 父章节编码（如"5.1"）
     */
    @Column(name = "parent_chapter_code", nullable = false, length = 50)
    private String parentChapterCode;

    /**
     * 新增章节名称（如"流程设计"、"功能设计"）
     */
    @Column(name = "section_name", nullable = false, length = 100)
    private String sectionName;

    /**
     * 新增章节内容（支持富文本）
     */
    @Column(name = "section_content", nullable = false, columnDefinition = "TEXT")
    private String sectionContent;

    /**
     * 章节排序号（用于控制显示顺序）
     */
    @Column(name = "section_order", nullable = false)
    private Integer sectionOrder;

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