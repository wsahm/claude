package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.OperationControlView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationControlViewRepository extends JpaRepository<OperationControlView, String>, JpaSpecificationExecutor<OperationControlView> {
    OperationControlView findByNameAndProjectId(String name, String projectId);
    List<OperationControlView> findByProjectId(String projectId);
}
