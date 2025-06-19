package com.sunsheen.mom.base.source.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.MaterialCodeEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.StatisticsVo;
import com.sunsheen.mom.base.source.repository.HotCountRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.BusinessComponentService;
import com.sunsheen.mom.base.source.service.HomeService;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final HotCountRepository hotCountRepository;

    private final PageFlowComponentService pageFlowComponentService;

    private final BusinessComponentService businessComponentService;

    @Override
    public Restful count() {
        List<StatisticsVo> statisticsVos = new ArrayList<>();
        statisticsVos.addAll(Arrays.stream(ResourceTypeEnums.values()).map(resourceTypeEnums -> {
            int count = resourceRepository.findByBucket(resourceTypeEnums.name()).size();
            StatisticsVo statisticsVo = new StatisticsVo();
            statisticsVo.setCode(resourceTypeEnums.name());
            statisticsVo.setName(resourceTypeEnums.getValue());
            statisticsVo.setCount(count);
            return statisticsVo;
        }).toList());
        statisticsVos.addAll(ResourceTypeEnums.findAllByPid(ResourceTypeEnums.object).stream().map(objectTypeEnums -> {
            int count = resourceRepository.countByResourceType_Code(objectTypeEnums.name());
            StatisticsVo statisticsVo = new StatisticsVo();
            statisticsVo.setCode(objectTypeEnums.name());
            statisticsVo.setName(objectTypeEnums.getValue());
            statisticsVo.setCount(count);
            return statisticsVo;
        }).toList());
        for (StatisticsVo s : statisticsVos) {
            if (ResourceTypeEnums.pageFlowComponent.name().equals(s.getCode())) {
                s.setCount(pageFlowComponentService.tree().getCount());
            } else if (ResourceTypeEnums.businessComponent.name().equals(s.getCode())) {
                s.setCount(businessComponentService.tree().getCount());
            }
        }
        return Restful.builder().data(statisticsVos).build();
    }

    @Override
    public Restful hotResourceCount(int top) {
        List<String> inType = new ArrayList<>();
        inType.add(ResourceTypeEnums.scene.name());
        inType.add(ResourceTypeEnums.sceneUnit.name());
        Specification<Reference> specification = (Root<Reference> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            query.groupBy(root.get("id"), root.get("resource"), root.get("parent"));
            query.orderBy(criteriaBuilder.desc(criteriaBuilder.count(root.get("resource"))));
            Join<Reference, Resource> join = root.join("resource", JoinType.LEFT);
            Join<Resource, ResourceType> join1 = join.join("resourceType", JoinType.LEFT);
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.in(join1.get("code")).value(inType));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        List<StatisticsVo> results = referenceRepository.findAll(specification)
                .stream()
                .collect(Collectors.groupingBy(Reference::getResource, Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> {
                    StatisticsVo vo = new StatisticsVo();
                    vo.setId(entry.getKey().getId());
                    vo.setCode(entry.getKey().getCode());
                    vo.setName(entry.getKey().getName());
                    vo.setType(entry.getKey().getCreator());
                    vo.setType(entry.getKey().getResourceType().getName());
                    vo.setCount(entry.getValue().intValue());
                    return vo;
                }).sorted((a, b) -> Integer.compare(b.getCount(), a.getCount())).limit(top).collect(Collectors.toList());
        return Restful.builder().data(results).build();
    }

	@Override
	public Restful<String> getCodeDetail(String code) {
        List<String> list = Arrays.stream(code.split("\\.")).toList();
        String tmp = "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); ++i) {
            String ans = MaterialCodeEnums.getDetails(list.get(i), tmp);
            if (StrUtil.isEmpty(ans)) {ans = "扩展";}
            sb.append(ans);
            if (i + 1 != list.size()) {sb.append('-');}
            tmp = list.get(i);
        }
        return Restful.<String>builder().data(sb.toString()).build();
    }

    @Override
    public Restful<List<HotCount>> hotCount(BaseLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        Page<HotCount> pages = hotCountRepository.findAll(PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "count")));
        List<HotCount> result = pages.getContent();
        for (int i = 0; i < result.size(); ++i) {
            result.get(i).setRank(page * limit + i + 1);
        }
        return Restful.<List<HotCount>>builder().count((int) pages.getTotalElements()).data(result).build();
    }
}
