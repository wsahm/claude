package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SceneUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SceneUnitRepository extends JpaRepository<SceneUnit,String>, JpaSpecificationExecutor<SceneUnit> {
    List<SceneUnit> findBySceneId(Long sceneId);
    SceneUnit findById(Long id);

    List<SceneUnit> findByIdIn(Collection<Long> ids);
}
