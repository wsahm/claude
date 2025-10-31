package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessUseCaseEnterprise;
import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterprise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemConfirmUseCaseEnterpriseRepository extends JpaRepository<SystemConfirmUseCaseEnterprise,String>, JpaSpecificationExecutor<SystemConfirmUseCaseEnterprise> {

    SystemConfirmUseCaseEnterprise findByItemId(String itemId);

    List<SystemConfirmUseCaseEnterprise> findByOperationControlViewId(Integer operationControlViewId);
}
