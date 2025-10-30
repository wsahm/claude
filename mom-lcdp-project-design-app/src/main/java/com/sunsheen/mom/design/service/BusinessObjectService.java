package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;

import java.util.List;

public interface BusinessObjectService {
    List<BusinessObject> findAll();

    List<BusinessObject> findByProjectId(String projectId);

    // BusinessObject findById(Integer id);

    // BusinessObject save(BusinessObject businessObject);

    // void deleteById(Integer id);
}