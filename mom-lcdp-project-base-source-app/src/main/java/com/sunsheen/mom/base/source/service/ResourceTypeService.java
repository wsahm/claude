package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;
import java.util.Map;

public interface ResourceTypeService {

    ResourceType findByCodeAndNameOrAdd(String code, String name);

    ResourceType findByCodeAndNameOrAdd(String code, String name, String parentCode);

    ResourceType findByCode(String code);

    Map<String, ResourceType> findAllToMap();

    List<ResourceType> findByCodeIn(List<String> names);

    Restful findAll();
}
