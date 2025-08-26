package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SceneUnitRelation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SceneUnitRelationRepository extends JpaRepository<SceneUnitRelation,String>, JpaSpecificationExecutor<SceneUnitRelation> {
    SceneUnitRelation findByPostSceneUnitId(Long postSceneUnitId);

    List<SceneUnitRelation> findByPreSceneUnitId(Long sceneUnitId);
}
