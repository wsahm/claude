package com.sunsheen.mom.base.source.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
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

    private final ResourceComponentRepository resourceComponentRepository;


    @Override
    public Restful count() {
        List<StatisticsVo> statisticsVos = Arrays.stream(ResourceTypeEnums.values()).map(resourceTypeEnums -> {
            int count = resourceRepository.countAllByResourceType_CodeAndBelongIsNull(resourceTypeEnums.name());
            StatisticsVo statisticsVo = new StatisticsVo();
            statisticsVo.setCode(resourceTypeEnums.name());
            statisticsVo.setName(resourceTypeEnums.getValue());
            statisticsVo.setCount(count);
            return statisticsVo;
        }).toList();
        Map<String, Integer> countMap = statisticsVos.stream().collect(Collectors.toMap(StatisticsVo::getCode, StatisticsVo::getCount));
        List<StatisticsVo> data = Arrays.stream(ResourceTypeEnums.values()).filter(item -> {
            // 去掉需求平台的
            if (item.name().startsWith("mrc")) {
                return false;
            }
            // 去掉二级资源，构件分类，作业流
            if (StrUtil.isNotBlank(item.getBelong())
                    || ResourceTypeEnums.componentType.name().equals(item.name())
                    || ResourceTypeEnums.pm.name().equals(item.name())
                    || ResourceTypeEnums.pageComponent.name().equals(item.name())) {
                return false;
            }
            // 去掉业务构件，替换成业务构件页面渲染、页面逻辑流、服务装配构件
            if (ResourceTypeEnums.businessComponent.name().equals(item.name())) {
                return false;
            }
            return true;
        }).map(item -> {
            StatisticsVo statisticsVo = new StatisticsVo();
            statisticsVo.setCode(item.name());
            statisticsVo.setName(item.getValue());
            Integer count = countMap.getOrDefault(item.name(), 0);
            // 如果有子元素则加上子元素的
            for (ResourceTypeEnums type : ResourceTypeEnums.findAllByPid(item)) {
                count += countMap.getOrDefault(type.name(), 0);
            }
            statisticsVo.setCount(count);
            return statisticsVo;
        }).toList();

        List<StatisticsVo> comps = Arrays.stream(ResourceComponentEnums.ResourceComponentType.values())
                .map(it -> {
                    int count = resourceComponentRepository.countByType(it.getCode());
                    StatisticsVo statisticsVo = new StatisticsVo();
                    statisticsVo.setCode(it.name());
                    statisticsVo.setName(it.getDesc());
                    statisticsVo.setCount(count);
                    return statisticsVo;
                }).toList();
        List<StatisticsVo> result = new ArrayList<>(data);
        result.addAll(comps);
        return Restful.builder().data(result).build();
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
            HotCount hotCount = result.get(i);
            hotCount.setRank(page * limit + i + 1);
            ResourceTypeEnums typeEnums = ResourceTypeEnums.findByName(hotCount.getType());
            if (Objects.nonNull(typeEnums)) {
                hotCount.setType(typeEnums.getValue());
            }
        }
        return Restful.<List<HotCount>>builder().count((int) pages.getTotalElements()).data(result).build();
    }
}
