package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.StatisticsVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.DomainService;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DomainServiceImpl implements DomainService {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    @Override
    public Restful count(List<String> skip) {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWith(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW);
        List<StatisticsVo> statisticsVos = resources.stream().map(resource -> {
            int totalSubResources = countSubResources(resource, skip);
            StatisticsVo statisticsVo = new StatisticsVo();
            statisticsVo.setId(resource.getId());
            statisticsVo.setCode(resource.getCode());
            statisticsVo.setName(resource.getName());
            statisticsVo.setCount(totalSubResources);
            return statisticsVo;
        }).toList();
        return Restful.builder().data(statisticsVos).build();
    }

    @Override
    public Restful tree(List<String> skip) {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWith(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW);
        List<ResourceTreeVo> resourceTreeVos = resources.stream().map(resource -> {
            List<ResourceTreeVo> sub = treeSubResources(resource, skip);
            ResourceTreeVo resourceTreeVo = new ResourceTreeVo();
            resourceTreeVo.setId(resource.getId());
            resourceTreeVo.setCode(resource.getCode());
            resourceTreeVo.setName(resource.getName());
            resourceTreeVo.setType(resource.getResourceType());
            resourceTreeVo.setCount(sub.size() + sub.stream().mapToInt(ResourceTreeVo::getCount).sum());
            resourceTreeVo.setChildren(sub);
            return resourceTreeVo;
        }).toList();
        return Restful.builder().data(resourceTreeVos).build();
    }

    private List<ResourceTreeVo> treeSubResources(Resource resource, List<String> skip) {
        List<Reference> references = referenceRepository.findByParent(resource);
        return references.stream().flatMap(reference -> {
            Resource subResource = reference.getResource();
            String typeCode = subResource.getResourceType().getCode();
            if (ObjectTypeEnums.data.name().equals(typeCode) || ObjectTypeEnums.service.name().equals(typeCode) || ObjectTypeEnums.role.name().equals(typeCode)) {
                return null;
            }
            if (CollUtil.isNotEmpty(skip) && skip.contains(typeCode)) {
                return treeSubResources(subResource, skip).stream();
            } else {
                ResourceTreeVo subResourceTreeVo = new ResourceTreeVo();
                subResourceTreeVo.setId(subResource.getId());
                subResourceTreeVo.setCode(subResource.getCode());
                subResourceTreeVo.setName(subResource.getName());
                subResourceTreeVo.setType(subResource.getResourceType());
                List<ResourceTreeVo> subChildren = treeSubResources(subResource, skip);
                subResourceTreeVo.setCount(subChildren.size() + subChildren.stream().mapToInt(ResourceTreeVo::getCount).sum());
                subResourceTreeVo.setChildren(subChildren);
                return Stream.of(subResourceTreeVo);
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private int countSubResources(Resource resource, List<String> skip) {
        List<Reference> references = referenceRepository.findByParent(resource);
        int count = (int) references.stream().filter(reference -> {
            String code = reference.getResource().getResourceType().getCode();
            return CollUtil.isEmpty(skip) || !skip.contains(code);
        }).count();
        for (Reference reference : references) {
            count += countSubResources(reference.getResource(), skip);
        }
        return count;
    }

}
