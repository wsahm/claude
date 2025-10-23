package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemUseCase;
import com.sunsheen.mom.design.pojo.entity.SystemUseCaseConfirm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemUseCaseRepository extends JpaRepository<SystemUseCase,String>, JpaSpecificationExecutor<SystemUseCase> {

    List<SystemUseCase> findByBusinessUseCaseIdIn(List<String> businessUseCaseIds);

    SystemUseCase findByNameAndBusinessUseCaseId(String name, String businessUseCaseId);

    List<SystemUseCase> findByName(String name);
}
