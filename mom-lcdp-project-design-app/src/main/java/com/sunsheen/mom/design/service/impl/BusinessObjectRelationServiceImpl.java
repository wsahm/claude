package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectRelation;
import com.sunsheen.mom.design.repository.BusinessObjectRelationRepository;
import com.sunsheen.mom.design.service.BusinessObjectRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessObjectRelationServiceImpl implements BusinessObjectRelationService {
    @Autowired
    private BusinessObjectRelationRepository businessObjectRelationRepository;

    @Override
    public List<BusinessObjectRelation> findAll() {
        return businessObjectRelationRepository.findAll();
    }

    // @Override
    // public BusinessObject findById(Integer id) {
    //     return businessObjectRepository.findById(id).orElse(null);
    // }

    // @Override
    // public BusinessObject save(BusinessObject businessObject) {
    //     return businessObjectRepository.save(businessObject);
    // }

    // @Override
    // public void deleteById(Integer id) {
    //     businessObjectRepository.deleteById(id);
    // }
}