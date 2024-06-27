package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.service.ReferenceService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReferenceServiceImpl implements ReferenceService {

    private final ReferenceRepository referenceRepository;

    public List<Reference> findByTypeCode(String typeCode) {
        Specification<Reference> specification = (root, criteriaQuery, criteriaBuilder) -> {
            Join<Reference, Resource> join = root.join("resource", JoinType.LEFT);
            Join<Resource, ResourceType> join1 = join.join("resourceType", JoinType.LEFT);
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            list.add(criteriaBuilder.equal(join1.get("code"), ResourceTypeEnums.domain.name()));
            list.add(criteriaBuilder.isNull(root.get("parent")));
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[list.size()]));
        };
        return referenceRepository.findAll(specification);
    }

    @Override
    public List<Reference> save(List<Reference> references) {
        Set<Resource> referenceKeys = references.stream().map(Reference::getResource).collect(Collectors.toSet());
        List<Reference> existingReferences = referenceRepository.findByResourceIn(referenceKeys);
        // 将已经存在的组合存储在一个集合中
        Set<String> existingReferenceKeys = existingReferences.stream()
                .map(ref -> ref.getResource().getId() + "-" + Optional.ofNullable(ref.getParent()).orElse(new Resource()).getId())
                .collect(Collectors.toSet());
        // 过滤掉已经存在的组合
        List<Reference> saveRef = references.stream()
                .filter(ref -> !existingReferenceKeys
                        .contains(ref.getResource().getId() + "-" + Optional.ofNullable(ref.getParent()).orElse(new Resource()).getId()))
                .collect(Collectors.toList());
        // 为新对象设置ID
        saveRef.forEach(ref -> {
            if (StrUtil.isEmpty(ref.getId())) {
                ref.setId(StrUtil.getPrimaryKey());
            }
        });
        return referenceRepository.saveAll(saveRef);
    }

    @Override
    public Map<String, Reference> findAllToMap() {
        List<Reference> references = referenceRepository.findAll();
        Map<String, Reference> referenceMap = new HashMap<>();
        for (Reference reference : references) {
            String id = reference.getResource().getId();
            referenceMap.put(id, reference);
        }
        return referenceMap;
    }
}
