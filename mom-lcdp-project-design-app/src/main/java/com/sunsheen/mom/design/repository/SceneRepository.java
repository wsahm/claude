package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Scene;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SceneRepository extends JpaRepository<Scene,String>, JpaSpecificationExecutor<Scene> {
    Optional<Scene> findById(String id);

    List<Scene> findByFactoryId(String factoryId);

    Scene findByName(String name);

    Scene findByNameAndBusinessAreaNameAndFactoryId(String name, String businessAreaName, String factoryId);

    List<Scene> findByBusinessAreaNameAndFactoryId(String businessAreaName, String factoryId);

    List<Scene> findByFactoryIdIn(Collection<String> factoryIds);

    List<Scene> findByNameAndBusinessAreaNameAndFactoryIdIn(String name, String businessAreaName, Collection<String> factoryIds);

    List<Scene> findByBusinessAreaNameAndFactoryIdIn(String businessAreaName, Collection<String> factoryIds);
}
