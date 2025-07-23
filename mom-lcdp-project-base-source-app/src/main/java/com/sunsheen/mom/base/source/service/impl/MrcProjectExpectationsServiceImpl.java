package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.MrcProjectExpectationsRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.MrcProjectExpectationsService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MrcProjectExpectationsServiceImpl implements MrcProjectExpectationsService {

    private final ResourceRepository resourceRepository;

    private final MrcProjectExpectationsRepository mrcProjectExpectationsRepository;

    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
//        String name = resourceLimitDto.getName();
//        String code = resourceLimitDto.getCode();
//        String type = resourceLimitDto.getType();
//        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
//            // 查询条件的集合
//            List<Predicate> list = new ArrayList<>();
//            if (StrUtil.isNotEmpty(name)) {
//                list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
//            }
//            if (StrUtil.isNotEmpty(code)) {
//                list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
//            }
//            if (!"1".equals(type) && StrUtil.isNotEmpty(type)) {
//                list.add(criteriaBuilder.equal(root.get("industry").get("id"), type));
//            } else {
//                list.add(criteriaBuilder.or(criteriaBuilder.isNull(root.get("industry")), criteriaBuilder.equal(root.get("industry").get("id"), "1")));
//            }
//            list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.mrcProjectExpectations.name()));
//            // 转数组
//            return criteriaBuilder.and(list.toArray(new Predicate[0]));
//        };
        //Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));

        //Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        //sql语句为：select r1_0.id,r1_0.attachments,r1_0.bucket,r1_0.code,r1_0.create_time,r1_0.creator,r1_0.description,r1_0.enabled,r1_0.file_name,r1_0.icon,r1_0.industry,r1_0.name,r1_0.origin,r1_0.resource_type,r1_0.update_time,r1_0.version from mom_resource r1_0 join mom_resource_type rt1_0 on rt1_0.id=r1_0.resource_type where r1_0.bucket = 'MrcProjectExpectations'
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcProjectExpectations.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findAllControlView(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlView.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findAllMrcRole(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcRole.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findAllBusinessGather(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcBusinessGather.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findDocGather(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcDocGather.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findControlIndex(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlIndex.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful findAllControlViewUnit(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlViewUnit.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }
}
