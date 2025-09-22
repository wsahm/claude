package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.FactoryBusinessProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactoryBusinessProcessRepository extends JpaRepository<FactoryBusinessProcess,String>, JpaSpecificationExecutor<FactoryBusinessProcess> {
    // 获取所有的工厂业务流程图数据
    List<FactoryBusinessProcess> findAll();
}
