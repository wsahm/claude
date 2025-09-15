package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectRelation;

import java.util.List;

public interface BusinessObjectRelationService {
    List<BusinessObjectRelation> findAll();

    // BusinessObject findById(Integer id);

    // BusinessObject save(BusinessObject businessObject);

    // void deleteById(Integer id);
}