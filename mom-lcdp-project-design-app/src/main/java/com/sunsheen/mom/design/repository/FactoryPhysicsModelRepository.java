package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.FactoryPhysicsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactoryPhysicsModelRepository extends JpaRepository<FactoryPhysicsModel, String>, JpaSpecificationExecutor<FactoryPhysicsModel> {
    FactoryPhysicsModel findByFactoryId(String factoryId);
}
