package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessProcessDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessProcessDiagramRepository extends JpaRepository<BusinessProcessDiagram, String>, JpaSpecificationExecutor<BusinessProcessDiagram> {
    List<BusinessProcessDiagram> findByFactoryId(String factoryId);

    BusinessProcessDiagram findByNameAndFactoryId(String name, String factoryId);
}
