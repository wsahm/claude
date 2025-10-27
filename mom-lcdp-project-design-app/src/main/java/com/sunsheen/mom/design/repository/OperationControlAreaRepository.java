package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.OperationControlArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationControlAreaRepository extends JpaRepository<OperationControlArea, String>, JpaSpecificationExecutor<OperationControlArea> {
    OperationControlArea findByNameAndProjectId(String name, String projectId);

    List<OperationControlArea> findByProjectId(String projectId);
}
