package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectDataItem;
import com.sunsheen.mom.design.repository.BusinessObjectDataItemRepository;
import com.sunsheen.mom.design.service.BusinessObjectDataItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessObjectDataItemServiceImpl implements BusinessObjectDataItemService {
    @Autowired
    private BusinessObjectDataItemRepository businessObjectDataItemRepository;

    @Override
    public List<BusinessObjectDataItem> findByBusinessObjectId(Integer businessObjectId) {
        return businessObjectDataItemRepository.findByBusinessObjectId(businessObjectId);
    }
}