package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SceneUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SceneUnitRepository extends JpaRepository<SceneUnit,String>, JpaSpecificationExecutor<SceneUnit> {
    List<SceneUnit> findBySceneId(String sceneId);
    Optional<SceneUnit> findById(String id);
    List<SceneUnit> findByIdIn(Collection<Long> ids);

    List<SceneUnit> findByName(String name);

    SceneUnit findByNameAndSceneId(String name, String sceneId);
}
