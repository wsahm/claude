package com.sunsheen.mom.design.repository;


import com.sunsheen.mom.design.pojo.entity.Recommend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendRepository extends JpaRepository<Recommend, String> {
    Recommend findByProjectId(String projectId);
}