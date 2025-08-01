package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.HistoricalClassification;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.HistoricalBindVo;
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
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
        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
                .build();
    }

    @Override
    public Restful HistoricalClassification() {
        ArrayList<HistoricalClassification> objects1 = new ArrayList<>();
        HistoricalClassification historicalClassification = new HistoricalClassification();
        String mrc_specialized = "专业";
        historicalClassification.setName(mrc_specialized);
        ArrayList<HistoricalClassification> objects = new ArrayList<>();
        HistoricalClassification historicalClassification1 = new HistoricalClassification();
        String mrc_factory = "工厂";
        historicalClassification1.setName(mrc_factory);
        ArrayList<HistoricalClassification> objects2 = new ArrayList<>();
        String mrc_factory_region = "业务域";
        HistoricalClassification historicalClassification2 = new HistoricalClassification(mrc_factory_region, null);
        ArrayList<HistoricalClassification> objects3 = new ArrayList<>();
        HistoricalClassification historicalClassification3 = new HistoricalClassification();
        String mrc_factory_scene = "业务场景及状态图和连线图";
        historicalClassification3.setName(mrc_factory_scene);
        ArrayList<HistoricalClassification> objects4 = new ArrayList<>();
        HistoricalClassification historicalClassification4 = new HistoricalClassification();
        String mrc_factory_scene_sline_history = "场景单元";
        historicalClassification4.setName(mrc_factory_scene_sline_history);
        objects4.add(historicalClassification4);


        historicalClassification3.setChildren(objects4);
        objects3.add(historicalClassification3);
        historicalClassification2.setChildren(objects3);
        objects2.add(historicalClassification2);
        historicalClassification1.setChildren(objects2);
        objects.add(historicalClassification1);
        historicalClassification.setChildren( objects);
        objects1.add(historicalClassification);
        HistoricalClassification historicalClassification5 = new HistoricalClassification();
        String mrc_enterprise_expectation_his = "期望";
        historicalClassification5.setName(mrc_enterprise_expectation_his);
        objects1.add(historicalClassification5);
        HistoricalClassification historicalClassification6 = new HistoricalClassification();
        String mrc_role = "角色";
        historicalClassification6.setName(mrc_role);
        objects1.add(historicalClassification6);
        HistoricalClassification historicalClassification7 = new HistoricalClassification();
        String mrc_business_gather = "业务对象";
        historicalClassification7.setName(mrc_business_gather);
        objects1.add(historicalClassification7);
        HistoricalClassification historicalClassification8 = new HistoricalClassification();
        String mrc_doc_gather = "业务文档";
        historicalClassification8.setName(mrc_doc_gather);
        objects1.add(historicalClassification8);

        HistoricalClassification historicalClassification9 = new HistoricalClassification();
        String mrc_control_view = "管控视图";
        historicalClassification9.setName(mrc_control_view);
        ArrayList<HistoricalClassification> objects5 = new ArrayList<>();
        HistoricalClassification historicalClassification10 = new HistoricalClassification();
        String mrc_control_view_unit = "视图单元";
        historicalClassification10.setName(mrc_control_view_unit);

        ArrayList<HistoricalClassification> objects6 = new ArrayList<>();
        HistoricalClassification historicalClassification11 = new HistoricalClassification();
        String mrc_control_index = "管控指标";
        historicalClassification11.setName(mrc_control_index);
        objects6.add(historicalClassification11);
        historicalClassification10.setChildren(objects6);
        objects5.add(historicalClassification10);
        historicalClassification9.setChildren(objects5);
        objects1.add(historicalClassification9);

        return Restful.builder().data(objects1).build();
    }

    @Override
    public Restful HistoricalBind(HistoricalBindVo historicalBindVo) {
        //根据id查询mom_resource数据
        List<String> id = historicalBindVo.getId();
        String modelId = historicalBindVo.getModelId();
        String fieldId = historicalBindVo.getFieldId();
        if (!id.isEmpty()){
            for (String s : id) {
                Resource resource = resourceRepository.findById(s).orElse(null);
                if (resource != null) {
                    resource.setModelId(modelId);
                }
                if (resource != null) {
                    resource.setFieldId(fieldId);
                }
                //修改 数据
//        if (resource != null) {
//            resourceRepository.delete(resource);
//        }
                Resource save = null;
                if (resource != null) {
                    save = resourceRepository.save(resource);
                }
            }
        }
        return Restful.builder().build();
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
            String url = "http://172.18.0.4:19385/momrc/api/v1/web/mrcEngineeringType/list";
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
