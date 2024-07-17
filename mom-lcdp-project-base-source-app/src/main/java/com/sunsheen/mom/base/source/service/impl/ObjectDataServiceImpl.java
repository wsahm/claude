package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ObjectDataLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ObjectDataService;
import com.sunsheen.mom.common.pojo.Restful;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObjectDataServiceImpl implements ObjectDataService {

    private final ResourceRepository resourceRepository;

    @Override
    public Restful find(ObjectDataLimitDto objectDataLimitDto) {
        int page = objectDataLimitDto.getPage();
        int limit = objectDataLimitDto.getLimit();
        String type = objectDataLimitDto.getType();
        String name = objectDataLimitDto.getName();

        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            if (StrUtil.isNotEmpty(name)) {
                list.add(criteriaBuilder.like(root.get("name"), name));
            }
            if (StrUtil.isNotEmpty(type)) {
                list.add(criteriaBuilder.equal(root.get("resourceType").get("id"), type));
            }
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[list.size()]));
        };
        Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }
}
