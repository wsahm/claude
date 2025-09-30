package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class DataUtil {
    public static List<ComponentTreeVo> getDomainTree(ResourceRepository resourceRepository, ReferenceRepository referenceRepository,
                                                      ResourceTypeEnums componentType, TreeQueryParams params) {
        List<Resource> pageList = resourceRepository.findAllByResourceType_code(componentType.name());
        Map<String, List<Resource>> pageGroupMap = pageList.stream().collect(Collectors.groupingBy(item -> {
            return StrUtil.isBlank(item.getDomainCode()) ? "YW.1.0006.": item.getDomainCode();
        }));
        return findChildren(pageGroupMap, resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name()), referenceRepository, params);
    }
    public static boolean isIndustry(Resource resource, String industryId) {
        if (Objects.nonNull(resource.getIndustry()) && !Objects.equals(resource.getIndustry().getId(), industryId)) {
            return false;
        }
        if (Objects.isNull(resource.getIndustry())) {
            boolean b = BaseSourceConstants.DEFAULT_INDUSTRY.stream().anyMatch(industry -> Objects.equals(industry.getId(), industryId));
            if (!b) {
                return false;
            }
        }
        return true;
    }
    public static List<ComponentTreeVo> findChildren(Map<String, List<Resource>> componentGroupMap, List<Resource> list,
                                                     ReferenceRepository referenceRepository, TreeQueryParams params) {
        List<ComponentTreeVo> result = new ArrayList<>();
        if (Objects.isNull(list)) {
            return result;
        }
        Map<String, List<Reference>> groupMap = referenceRepository.findByParentIn(list).stream().collect(Collectors.groupingBy(v -> v.getParent().getId()));
        for (Resource resource : list) {
            if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name())
                    && !resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
                continue;
            }
            ComponentTreeVo componentTreeVo = new ComponentTreeVo();
            componentTreeVo.setId(resource.getId());
            componentTreeVo.setName(resource.getName());
            componentTreeVo.setVersion(resource.getVersion());
            componentTreeVo.setIsLeaf(false);
            componentTreeVo.setChildren(new ArrayList<>());
            componentTreeVo.setResourceType(BeanUtil.toBean(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
            if (componentGroupMap.containsKey(resource.getCode())) {
                for (Resource page : componentGroupMap.get(resource.getCode())) {
                    if (!isIndustry(page, params.getIndustryId())) {
                        continue;
                    }
                    ComponentTreeVo pageTreeVo = new ComponentTreeVo();
                    pageTreeVo.setId(page.getId());
                    pageTreeVo.setName(page.getName());
                    pageTreeVo.setIsLeaf(true);
                    pageTreeVo.setNum(1);
                    pageTreeVo.setComponentCount(1);
                    pageTreeVo.setChildren(new ArrayList<>());
                    pageTreeVo.setVersion(page.getVersion());
                    pageTreeVo.setResourceType(BeanUtil.toBean(page.getResourceType(), ResourceTreeVo.ResourceType.class));
                    componentTreeVo.getChildren().add(pageTreeVo);
                }
            }

            if (groupMap.containsKey(resource.getId())) {
                componentTreeVo.getChildren().addAll(findChildren(componentGroupMap, groupMap.get(resource.getId()).stream().map(Reference::getResource).toList(),
                        referenceRepository, params));
            }
            componentTreeVo.setNum(componentTreeVo.getChildren().size());
            componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
            result.add(componentTreeVo);
        }
        return result;
    }
}
