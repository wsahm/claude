package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectDataItem;

import java.util.List;

public interface BusinessObjectDataItemService {
    List<BusinessObjectDataItem> findByBusinessObjectId(Integer businessObjectId);
}