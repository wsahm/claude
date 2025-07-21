package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.DataModelService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DataModelServiceImpl implements DataModelService {
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private ResourceService resourceService;
    @Override
    public Restful list() {
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.dataModel.name());
        return Restful.builder().data(resources).count(resources.size()).build();
    }

    @Override
    public Restful<?> findPage(ComponentLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        String vagueName = limitDto.getName();
        Specification<com.sunsheen.mom.base.source.pojo.entity.Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> list = new ArrayList<>();
            Predicate typeCode = criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.dataModel.name());
            list.add(typeCode);
            if (StrUtil.isNotEmpty(limitDto.getType())) {
                List<String> data = resourceService.getAllChildResourceTypeIds(limitDto.getType()).getData();
                Predicate predicate = root.get("id").in(data);
                list.add(predicate);
            }
            if (StrUtil.isNotEmpty(vagueName)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
            }
            if (StrUtil.isNotEmpty(limitDto.getId())) {
                list.add(criteriaBuilder.equal(root.get("id"), limitDto.getId()));
            }
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Page<?> leaf = resourceRepository.findAll(specification, PageRequest.of(page, limit));

        return Restful.builder().count((int) leaf.getTotalElements()).data(leaf.getContent()).build();
    }

    @Override
    public Restful<?> tree() {
        return null;
    }

    @Override
    public Restful<?> editDataModel(DataModelMetadata dataModelMetadata) {
        return null;
    }

    @Override
    public Restful<?> findById(String id) {
        Optional<?> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.ok("");
        }
        return Restful.builder().data(optional.get()).msg("获取成功").build();
    }
}
