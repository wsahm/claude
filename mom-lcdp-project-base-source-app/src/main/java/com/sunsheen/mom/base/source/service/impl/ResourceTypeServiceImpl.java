package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.ResourceTypeService;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResourceTypeServiceImpl implements ResourceTypeService {

    public final ResourceTypeRepository resourceTypeRepository;

    @Override
    public ResourceType findByCodeAndNameOrAdd(String code, String name) {
        ResourceType resourceType = resourceTypeRepository.findByCodeAndName(code, name);
        if (ObjectUtil.isEmpty(resourceType)) {
            ResourceType add = new ResourceType();
            add.setId(StrUtil.getPrimaryKey());
            add.setCode(code);
            add.setName(name);
            resourceType = resourceTypeRepository.save(add);
        }
        return resourceType;
    }

    @Override
    public ResourceType findByCodeAndNameOrAdd(String code, String name, String parentCode) {
        ResourceType patent = resourceTypeRepository.findByCode(parentCode);
        ResourceType secondType = resourceTypeRepository.findByCodeAndNameAndParent(code, name, patent);
        if (ObjectUtil.isEmpty(secondType)) {
            ResourceType add = new ResourceType();
            add.setId(StrUtil.getPrimaryKey());
            add.setCode(code);
            add.setName(name);
            add.setParent(patent);
            secondType = resourceTypeRepository.save(add);
        }
        return secondType;
    }

    @Override
    public ResourceType findByCode(String code) {
        return resourceTypeRepository.findByCode(code);
    }

    @Override
    public Map<String, ResourceType> findAllToMap() {
        List<ResourceType> resourceTypes = resourceTypeRepository.findAll();
        Map<String, ResourceType> resourceTypeMap = new HashMap<>();
        for (ResourceType resourceType : resourceTypes) {
            resourceTypeMap.put(resourceType.getCode(), resourceType);
        }
        return resourceTypeMap;
    }

    @Override
    public List<ResourceType> findByCodeIn(List<String> names) {
        return resourceTypeRepository.findByCodeIn(names);
    }

    @Override
    public Restful findAll() {
        List<ResourceType> resourceTypes = resourceTypeRepository.findAll();
        resourceTypes = resourceTypes.stream().filter(resourceType -> !resourceType.getCode().equals(ResourceTypeEnums.object.name())).toList();
        return Restful.builder().msg("查询成功").count(resourceTypes.size()).data(resourceTypes).build();
    }


}
