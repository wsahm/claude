package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessObjectRepository extends JpaRepository<BusinessObject, Integer> {
    BusinessObject findByNameAndProjectId(String name, String projectId);
    // 依据工程id查询所有业务对象
    List<BusinessObject> findByProjectId(String projectId);
}