package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.SystemInteractiveTimeDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemInteractiveTimeDiagramRepository extends JpaRepository<SystemInteractiveTimeDiagram,String>, JpaSpecificationExecutor<SystemInteractiveTimeDiagram>{
    SystemInteractiveTimeDiagram findBySystemUseCaseId(String systemUseCaseId);

    void deleteSystemInteractiveTimeDiagramBySystemUseCaseId(String systemUseCaseId);
}
