package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.FlowDiagram;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FlowDiagramTotalRepository extends JpaRepository<FlowDiagramTotal,String>, JpaSpecificationExecutor<FlowDiagramTotal> {
    FlowDiagramTotal findBySceneId(String sceneId);

    void deleteFlowDiagramTotalBySceneId(String sceneId);
}
