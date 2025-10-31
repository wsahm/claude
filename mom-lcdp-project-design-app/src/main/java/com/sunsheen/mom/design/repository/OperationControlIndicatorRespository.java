package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.OperationControlIndicator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationControlIndicatorRespository extends JpaRepository<OperationControlIndicator, String>, JpaSpecificationExecutor<OperationControlIndicator> {
    List<OperationControlIndicator> findByProjectId(String projectId);

    OperationControlIndicator findByDimensionAndNameAndTypeAndProjectId(String dimension, String name, String type, String projectId);
}
