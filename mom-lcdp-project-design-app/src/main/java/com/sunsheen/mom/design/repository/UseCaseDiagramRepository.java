package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UseCaseDiagramRepository extends JpaRepository<UseCaseDiagram,Long>, JpaSpecificationExecutor<UseCaseDiagram> {
    List<UseCaseDiagram> findAllBySceneId(Long sceneId);

    List<UseCaseDiagram> findBySceneId(Long sceneId);
}
