package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.FlowDiagram;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlowDiagramRepository extends JpaRepository<FlowDiagram,String>, JpaSpecificationExecutor<FlowDiagram> {
    FlowDiagram findByUseCaseDiagramId(String useCaseDiagramId);

    void deleteByUseCaseDiagramId(String useCaseDiagramId);
}
