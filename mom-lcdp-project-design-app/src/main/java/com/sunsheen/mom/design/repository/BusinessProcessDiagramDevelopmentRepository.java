package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessProcessDiagram;
import com.sunsheen.mom.design.pojo.entity.BusinessProcessDiagramDevelopment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessProcessDiagramDevelopmentRepository extends JpaRepository<BusinessProcessDiagramDevelopment, String>, JpaSpecificationExecutor<BusinessProcessDiagramDevelopment> {
    BusinessProcessDiagramDevelopment findByBusinessProcessDiagramId(Integer businessProcessDiagramId);
}
