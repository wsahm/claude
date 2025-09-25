package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessObjectRepository extends JpaRepository<BusinessObject, Integer> {
    BusinessObject findByNameAndProjectId(String name, String projectId);
}