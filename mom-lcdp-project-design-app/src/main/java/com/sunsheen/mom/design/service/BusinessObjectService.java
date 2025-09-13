package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;

import java.util.List;

public interface BusinessObjectService {
    List<BusinessObject> findAll();

    // BusinessObject findById(Integer id);

    // BusinessObject save(BusinessObject businessObject);

    // void deleteById(Integer id);
}