package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.SpecializedService;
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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName: SpecializedServiceImpl
 * Package: com.sunsheen.mom.base.source.service.impl
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/15 14:46
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecializedServiceImpl implements SpecializedService {

    private final ResourceRepository resourceRepository;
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
//            list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.scene.name()));
//            // 转数组
//            return criteriaBuilder.and(list.toArray(new Predicate[0]));
//        };
//        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        PageRequest createTime = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcSpecialized.name(),createTime);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful<SceneDetailsVo> findById(String id) {
        return null;
    }
}
