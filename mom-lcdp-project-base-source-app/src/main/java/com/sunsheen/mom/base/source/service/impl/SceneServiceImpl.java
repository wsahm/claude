package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.SceneService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SceneServiceImpl implements SceneService {

    private final ResourceRepository resourceRepository;

    public final StorageStrategy storageStrategy;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.scene.name());
        return Restful.builder().data(resources).build();
    }
}
