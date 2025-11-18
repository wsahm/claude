package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessUseCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessUseCaseRepository extends JpaRepository<BusinessUseCase,String>, JpaSpecificationExecutor<BusinessUseCase> {
    List<BusinessUseCase> findBySceneUnitIdIn(Collection<String> sceneUnitIds);

    Optional<BusinessUseCase> findById(String id);
    BusinessUseCase findByNameAndSceneUnitId(String name, String sceneUnitId);

    BusinessUseCase findByCode(String code);
}
