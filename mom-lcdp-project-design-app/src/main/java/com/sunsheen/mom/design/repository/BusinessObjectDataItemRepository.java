package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObjectDataItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessObjectDataItemRepository extends JpaRepository<BusinessObjectDataItem, Integer> {
    List<BusinessObjectDataItem> findByBusinessObjectId(Integer businessObjectId);

    BusinessObjectDataItem findByNameAndBusinessObjectId(String name, Integer businessObjectId);
}