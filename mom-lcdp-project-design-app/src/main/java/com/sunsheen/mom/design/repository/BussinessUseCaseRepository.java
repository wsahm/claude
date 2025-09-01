package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BussinessUseCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BussinessUseCaseRepository extends JpaRepository<BussinessUseCase,Long>, JpaSpecificationExecutor<BussinessUseCase> {
    List<BussinessUseCase> findBySceneUnitIdIn(Collection<Long> sceneUnitIds);
}
