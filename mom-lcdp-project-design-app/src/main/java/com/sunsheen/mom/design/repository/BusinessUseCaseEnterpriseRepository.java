package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessUseCaseEnterprise;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagramEnterprise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessUseCaseEnterpriseRepository extends JpaRepository<BusinessUseCaseEnterprise,String>, JpaSpecificationExecutor<BusinessUseCaseEnterprise> {
    BusinessUseCaseEnterprise findByItemId(String itemId);
}
