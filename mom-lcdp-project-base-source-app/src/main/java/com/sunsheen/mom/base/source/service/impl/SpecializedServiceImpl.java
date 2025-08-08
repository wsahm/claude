package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ResourceFieldAndModelVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.repository.FieldAndModelRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.SpecializedService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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

    private final FieldAndModelRepository fieldAndModelRepository;
    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();

        // 创建分页和排序
        PageRequest pageRequest = PageRequest.of(
                page < 1 ? 0 : page - 1,
                limit,
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        // 构建查询条件
        Specification<Resource> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 固定条件：资源类型为mrcSpecialized
            predicates.add(criteriaBuilder.equal(
                    root.get("resourceType").get("code"),
                    ResourceTypeEnums.mrcSpecialized.name()
            ));

            // 添加名称模糊查询条件（如果name不为空）
            if (StringUtils.isNotBlank(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        // 执行查询
        Page<Resource> resources = resourceRepository.findAll(spec, pageRequest);
// 把resources的数据复制到resourceFieldAndModelVos
        Page<ResourceFieldAndModelVo> resourceFieldAndModelVos = resources.map(resource -> {
            ResourceFieldAndModelVo vo = new ResourceFieldAndModelVo();
            // 复制需要的字段
            vo.setId(resource.getId());
            vo.setCode(resource.getCode());
            vo.setName(resource.getName());
            vo.setDescription(resource.getDescription());
            vo.setVersion(resource.getVersion());
            vo.setCreateTime(resource.getCreateTime());
            vo.setUpdateTime(resource.getUpdateTime());
            vo.setMrcJson(resource.getMrcJson());
            //根据数据id去field_and_model表查询领域和模式
            vo.setFieldAndModelVos(fieldAndModelRepository.findAllFieldAndModelByDataId(resource.getId()));
            return vo;
        });

        return Restful.builder()
                .count((int) resourceFieldAndModelVos.getTotalElements())
                .data(resourceFieldAndModelVos.getContent())
                .build();
    }

    @Override
    public Restful<SceneDetailsVo> findById(String id) {
        return null;
    }
}
