package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.WordSectionContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordSectionContentRepository extends JpaRepository<WordSectionContent, Long> {
    List<WordSectionContent> findByParentChapterCodeOrderBySectionOrder(String parentChapterCode);
}