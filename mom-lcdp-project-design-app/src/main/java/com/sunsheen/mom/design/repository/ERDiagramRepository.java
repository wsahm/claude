package com.sunsheen.mom.design.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sunsheen.mom.design.pojo.entity.ERDiagram;
import java.util.Optional;

@Repository
public interface ERDiagramRepository extends JpaRepository<ERDiagram, Long> {
    // 根据name查询记录
    Optional<ERDiagram> findByName(String name);

    Optional<ERDiagram> findBySceneId(String sceneId);
}