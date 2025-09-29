package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.WordImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WordImageRepository extends JpaRepository<WordImage, Long> {
    // 返回所有匹配的图片（可能为0、1或多张）
    List<WordImage> findByChapterCode(String chapterCode);
    
    List<WordImage> findByChapterCodeIn(List<String> chapterCodes); // 批量查询（可选）
}