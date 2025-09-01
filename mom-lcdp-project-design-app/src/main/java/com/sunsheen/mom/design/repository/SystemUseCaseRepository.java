package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemUseCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SystemUseCaseRepository extends JpaRepository<SystemUseCase,Long>, JpaSpecificationExecutor<SystemUseCase> {

    List<SystemUseCase> findByBussinessUseCaseIdIn(Collection<Long> bussinessUseCaseIds);
}
