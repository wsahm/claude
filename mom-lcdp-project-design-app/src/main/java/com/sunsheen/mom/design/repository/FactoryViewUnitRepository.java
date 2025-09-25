package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessUseCase;
import com.sunsheen.mom.design.pojo.entity.FactoryViewUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface FactoryViewUnitRepository extends JpaRepository<FactoryViewUnit,String>, JpaSpecificationExecutor<FactoryViewUnit> {
    List<FactoryViewUnit> findByViewIdIn(Collection<String> viewIds);
}
