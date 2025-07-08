package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.DataModelService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataModelServiceImpl implements DataModelService {
    @Resource
    private ResourceRepository resourceRepository;
    @Override
    public Restful list() {
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.dataModel.name());
        return Restful.builder().data(resources).count(resources.size()).build();
    }
}
