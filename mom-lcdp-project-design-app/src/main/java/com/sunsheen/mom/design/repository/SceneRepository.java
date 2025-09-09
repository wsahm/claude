package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Scene;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SceneRepository extends JpaRepository<Scene,String>, JpaSpecificationExecutor<Scene> {
    Optional<Scene> findById(String id);
}
