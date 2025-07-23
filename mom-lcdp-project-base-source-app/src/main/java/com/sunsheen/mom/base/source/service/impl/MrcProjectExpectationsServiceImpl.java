package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.HistoricalClassification;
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

    @Override
    public Restful HistoricalClassification() {
        ArrayList<HistoricalClassification> objects1 = new ArrayList<>();
        HistoricalClassification historicalClassification = new HistoricalClassification();
        historicalClassification.setName("企业运营管控需求采集");
        ArrayList<String> children = new ArrayList<>();
        String mrc_control_view = "管控视图";
        children.add(mrc_control_view);
        String mrc_role = "角色";
        children.add(mrc_role);
        String mrc_control_index = "管控指标";
        children.add(mrc_control_index);
        String mrc_business_gather = "业务对象";
        children.add(mrc_business_gather);
        String mrc_doc_gather = "业务文档";
        children.add(mrc_doc_gather);
        historicalClassification.setChildren(children);
        objects1.add(historicalClassification);

        HistoricalClassification historicalClassification1 = new HistoricalClassification();
        historicalClassification1.setName("生产运行管控需求采集");
        ArrayList<String> objects = new ArrayList<>();
        String mrc_specialized = "专业";
        objects.add(mrc_specialized);
        String mrc_factory = "工厂";
        objects.add(mrc_factory);
        String mrc_factory_region = "业务域";
        objects.add(mrc_factory_region);
        String mrc_factory_scene = "业务场景";
        objects.add(mrc_factory_scene);
        String mrc_factory_scene_sline_history = "历史场景连线图";
        objects.add(mrc_factory_scene_sline_history);
        String mrc_factory_scene_snode_history = "历史场景状态图";
        objects.add(mrc_factory_scene_snode_history);
        String mrc_scene_units = "场景单元";
        objects.add(mrc_scene_units);
        historicalClassification1.setChildren(objects);
        objects1.add(historicalClassification1);
        return Restful.builder().data(objects1).build();
    }
}
