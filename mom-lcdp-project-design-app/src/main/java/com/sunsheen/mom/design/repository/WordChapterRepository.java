package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.WordChapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WordChapterRepository extends JpaRepository<WordChapter, Long> {
    
    // 根据章节编码查询章节信息
    Optional<WordChapter> findByChapterCode(String chapterCode);
}