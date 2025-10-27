package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.OperationControlUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationControlUnitRepository extends JpaRepository<OperationControlUnit, String>, JpaSpecificationExecutor<OperationControlUnit> {
    OperationControlUnit findByNameAndAreaId(String name, Integer areaId);

    List<OperationControlUnit> findByAreaId(Integer id);
}
