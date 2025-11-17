package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemUseCase;
import com.sunsheen.mom.design.pojo.entity.SystemUseCaseConfirm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public interface SystemUseCaseConfirmRepository extends JpaRepository<SystemUseCaseConfirm,String>, JpaSpecificationExecutor<SystemUseCaseConfirm> {

    List<SystemUseCase> findByBusinessUseCaseIdIn(List<String> businessUseCaseIds);

    SystemUseCaseConfirm findByItemId(String itemId);

    SystemUseCaseConfirm findByid(String id);

    List<SystemUseCaseConfirm> findByBusinessUseCaseId(String id);

    List<SystemUseCaseConfirm> findSystemUseCaseConfirmByBusinessUseCaseIdIn(ArrayList<String> businessUseCaseIds);

    List<SystemUseCaseConfirm> findByName(String name);

    List<SystemUseCaseConfirm> findByCodeIn(List<String> collect);

    List<SystemUseCaseConfirm> findByCode(String code);
}
