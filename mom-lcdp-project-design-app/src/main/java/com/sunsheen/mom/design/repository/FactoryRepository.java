package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Factory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface FactoryRepository extends JpaRepository<Factory, String>, JpaSpecificationExecutor<Factory> {
    List<Factory> findByMajorId(String majorId);

    Factory findByName(String name);

    Factory findByMajorIdAndName(String majorId, String name);

    List<Factory> findByMajorIdIn(Collection<String> majorIds);
}