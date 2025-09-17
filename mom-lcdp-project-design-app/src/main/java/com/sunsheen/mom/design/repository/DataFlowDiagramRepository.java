package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataFlowDiagramRepository extends JpaRepository<DataFlowDiagram,String>, JpaSpecificationExecutor<DataFlowDiagram> {
    DataFlowDiagram findBySceneId(String sceneId);
}
