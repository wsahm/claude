package com.sunsheen.mom.design.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "word_chapter")
@Data
public class WordChapter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chapter_code", nullable = false)
    private String chapterCode;

    @Column(name = "old_chapter_name", nullable = false)
    private String oldChapterName;

    @Column(name = "new_chapter_name", nullable = false)
    private String newChapterName;

    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}