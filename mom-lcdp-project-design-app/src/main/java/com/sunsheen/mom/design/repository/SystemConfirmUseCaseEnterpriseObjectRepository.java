package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterpriseObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemConfirmUseCaseEnterpriseObjectRepository extends JpaRepository<SystemConfirmUseCaseEnterpriseObject,String>, JpaSpecificationExecutor<SystemConfirmUseCaseEnterpriseObject> {
    List<SystemConfirmUseCaseEnterpriseObject> findBySystemUseCaseConfirmEnterpriseId(String systemUseCaseConfirmEnterpriseId);

    void deleteBySystemUseCaseConfirmEnterpriseId(String systemUseCaseConfirmEnterpriseId);
}
