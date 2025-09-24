package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.DataFlowDiagramFactory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataFlowDiagramFactoryRepository extends JpaRepository<DataFlowDiagramFactory,String>, JpaSpecificationExecutor<DataFlowDiagramFactory> {
    DataFlowDiagramFactory findByFactoryId(String factoryId);
}
