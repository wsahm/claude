package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.AssembleComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssembleComponentServiceImpl implements AssembleComponentService {
    private final ResourceRepository resourceRepository;
    @Override
    public Restful<?> findAll() {
        List<Resource> list = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.assemble.name());
        return Restful.okWithData(list);
    }
}
