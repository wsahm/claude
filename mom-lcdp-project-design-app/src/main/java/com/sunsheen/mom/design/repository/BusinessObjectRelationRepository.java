package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessObjectRelationRepository extends JpaRepository<BusinessObjectRelation, Integer> {
}