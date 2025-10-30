package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import com.sunsheen.mom.design.repository.BusinessObjectRepository;
import com.sunsheen.mom.design.service.BusinessObjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessObjectServiceImpl implements BusinessObjectService {
    @Autowired
    private BusinessObjectRepository businessObjectRepository;

    @Override
    public List<BusinessObject> findAll() {
        return businessObjectRepository.findAll();
    }

    @Override
    public List<BusinessObject> findByProjectId(String projectId) {
        return businessObjectRepository.findByProjectId(projectId);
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