package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.FieldAndModel;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.HistoricalBindVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceFieldAndModelVo;
import com.sunsheen.mom.base.source.repository.FieldAndModelRepository;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MrcProjectExpectationsServiceImpl implements MrcProjectExpectationsService {

    private final ResourceRepository resourceRepository;

    private final MrcProjectExpectationsRepository mrcProjectExpectationsRepository;

    private final FieldAndModelRepository fieldAndModelRepository;

    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcProjectExpectations.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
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
                    ResourceTypeEnums.mrcProjectExpectations.name()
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
    public Restful findAllControlView(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlView.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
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
                    ResourceTypeEnums.mrcControlView.name()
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
    public Restful findAllMrcRole(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcRole.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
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
                    ResourceTypeEnums.mrcRole.name()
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
    public Restful findAllBusinessGather(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcBusinessGather.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();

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
                    ResourceTypeEnums.mrcBusinessGather.name()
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
    public Restful findDocGather(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcDocGather.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();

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
                    ResourceTypeEnums.mrcDocGather.name()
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
    public Restful findControlIndex(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlIndex.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();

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
                    ResourceTypeEnums.mrcControlIndex.name()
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
    public Restful findAllControlViewUnit(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        //Page<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.mrcControlViewUnit.name(), PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime")));
        //return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();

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
                    ResourceTypeEnums.mrcControlViewUnit.name()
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
    public Restful HistoricalBind(HistoricalBindVo historicalBindVo) {
        //根据id查询mom_resource数据
        List<String> id = historicalBindVo.getId();
        String modelId = historicalBindVo.getModelId();
        String fieldId = historicalBindVo.getFieldId();
        if (!id.isEmpty()){
            for (String s : id) {
               //往field_and_model插入数据
                FieldAndModel fieldAndModel = new FieldAndModel();
                fieldAndModel.setDataId(s);
                fieldAndModel.setFieldId(fieldId);
                fieldAndModel.setModelId(modelId);
                fieldAndModelRepository.save(fieldAndModel);
            }
        }
        return Restful.builder().data(true).build();
    }

    // 如果没有RestTemplate bean，需要创建一个配置类
    @Component
    @RequiredArgsConstructor
    public class RestTemplateConfig {

        @Bean
        public RestTemplate restTemplate() {
            return new RestTemplate();
        }
    }

    @Override
    public Restful secondaryTreeInterface() {
        //远程调用这个接口是get请求,没有请求参数:http://172.18.0.4:19385/momrc/api/v1/web/mrcEngineeringType/list
        try {
            String url = "http://momrc.it.sunsheen.cn/interface/api/v1/web/mrcEngineeringType/list";
            RestTemplate restTemplate = new RestTemplate();

            // 创建响应类型引用
            ParameterizedTypeReference<Map<String, Object>> responseType =
                    new ParameterizedTypeReference<Map<String, Object>>() {};

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, responseType);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                if ("200".equals(String.valueOf(responseBody.getOrDefault("code", "")))
                        && responseBody.containsKey("data")) {
                    return Restful.builder()
                            .data(responseBody.get("data"))
                            .build();
                }
            }
            return Restful.builder().build();
        } catch (Exception e) {
            log.error("调用远程接口失败: ", e);
            return Restful.builder().build();
        }
    }
}
