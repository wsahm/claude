package com.sunsheen.mom.design.repository;


import com.sunsheen.mom.design.pojo.entity.OperationControlViewUnit;
import com.sunsheen.mom.design.pojo.entity.Recommend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationControlViewUnitRepository extends JpaRepository<OperationControlViewUnit, Integer> {
    List<OperationControlViewUnit> findByName(String name);

    OperationControlViewUnit findByNameAndCode(String name, String code);

    List<OperationControlViewUnit> findByOperationControlViewId(Integer operationControlViewId);

    OperationControlViewUnit findByNameAndCodeAndOperationControlViewId(String name, String code, Integer operationControlViewId);
}