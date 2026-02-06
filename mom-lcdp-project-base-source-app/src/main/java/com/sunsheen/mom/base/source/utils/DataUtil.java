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

import java.util.*;
import java.util.stream.Collectors;

public class DataUtil {

    /**
     * 优化后的获取领域树方法
     * 核心思路：一次性加载所有数据，在内存中构建树结构
     */
    public static List<ComponentTreeVo> getDomainTree(ResourceRepository resourceRepository,
                                                      ReferenceRepository referenceRepository,
                                                      ResourceTypeEnums componentType,
                                                      TreeQueryParams params) {
        // ============ 第1步：一次性查询所有需要的资源 ============
        List<String> typeCodes = Arrays.asList(
                ResourceTypeEnums.domain.name(),
                ResourceTypeEnums.subDomain.name(),
                componentType.name()
        );
        List<Resource> allResources = resourceRepository.findAllByResourceType_codeIn(typeCodes);

        // ============ 第2步：按类型分组 ============
        Map<String, List<Resource>> resourcesByType = allResources.stream()
                .collect(Collectors.groupingBy(r -> r.getResourceType().getCode()));

        List<Resource> domains = resourcesByType.getOrDefault(ResourceTypeEnums.domain.name(), new ArrayList<>());
        List<Resource> subDomains = resourcesByType.getOrDefault(ResourceTypeEnums.subDomain.name(), new ArrayList<>());
        List<Resource> components = resourcesByType.getOrDefault(componentType.name(), new ArrayList<>());

        // ============ 第3步：组件按 domainCode 分组 ============
        Map<String, List<Resource>> componentGroupMap = components.stream()
                .collect(Collectors.groupingBy(item ->
                        StrUtil.isBlank(item.getDomainCode()) ? BaseSourceConstants.OTHER_DOMAIN_CODE : item.getDomainCode()
                ));

        // ============ 第4步：一次性查询所有 Reference 关系 ============
        List<Resource> allDomainAndSubDomain = new ArrayList<>();
        allDomainAndSubDomain.addAll(domains);
        allDomainAndSubDomain.addAll(subDomains);

        // 只查询一次！
        List<Reference> allReferences = allDomainAndSubDomain.isEmpty()
                ? new ArrayList<>()
                : referenceRepository.findByParentIn(allDomainAndSubDomain);

        // ============ 第5步：构建父ID -> 子资源列表的映射 ============
        Map<String, List<Resource>> childrenMap = allReferences.stream()
                .collect(Collectors.groupingBy(
                        ref -> ref.getParent().getId(),
                        Collectors.mapping(Reference::getResource, Collectors.toList())
                ));

        // ============ 第6步：找出顶级域（没有父级的域） ============
        Set<String> hasParentIds = allReferences.stream()
                .map(ref -> ref.getResource().getId())
                .collect(Collectors.toSet());

        List<Resource> topDomains = domains.stream()
                .filter(d -> !hasParentIds.contains(d.getId()))
                .collect(Collectors.toList());

        // ============ 第7步：在内存中递归构建树 ============
        return buildTreeInMemory(topDomains, componentGroupMap, childrenMap, params);
    }

    /**
     * 在内存中构建树（不再查询数据库）
     */
    private static List<ComponentTreeVo> buildTreeInMemory(List<Resource> resources,
                                                           Map<String, List<Resource>> componentGroupMap,
                                                           Map<String, List<Resource>> childrenMap,
                                                           TreeQueryParams params) {
        List<ComponentTreeVo> result = new ArrayList<>();
        if (resources == null || resources.isEmpty()) {
            return result;
        }

        for (Resource resource : resources) {
            String typeCode = resource.getResourceType().getCode();
            if (!typeCode.equals(ResourceTypeEnums.domain.name())
                    && !typeCode.equals(ResourceTypeEnums.subDomain.name())) {
                continue;
            }

            ComponentTreeVo treeVo = buildComponentTreeVo(resource);

            // 添加该域下的组件（叶子节点）
            addComponents(treeVo, resource.getCode(), componentGroupMap, params);

            // 递归添加子域（从内存Map中获取，不再查数据库！）
            List<Resource> children = childrenMap.get(resource.getId());
            if (children != null && !children.isEmpty()) {
                List<ComponentTreeVo> childTree = buildTreeInMemory(children, componentGroupMap, childrenMap, params);
                treeVo.getChildren().addAll(childTree);
            }

            // 计算统计数据
            treeVo.setNum(treeVo.getChildren().size());
            treeVo.setComponentCount(treeVo.getChildren().stream()
                    .mapToInt(ComponentTreeVo::getComponentCount).sum());

            result.add(treeVo);
        }
        return result;
    }

    /**
     * 构建树节点 VO
     */
    private static ComponentTreeVo buildComponentTreeVo(Resource resource) {
        ComponentTreeVo vo = new ComponentTreeVo();
        vo.setId(resource.getId());
        vo.setName(resource.getName());
        vo.setVersion(resource.getVersion());
        vo.setIsLeaf(false);
        vo.setChildren(new ArrayList<>());
        vo.setResourceType(BeanUtil.toBean(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
        return vo;
    }

    /**
     * 添加组件到树节点
     */
    private static void addComponents(ComponentTreeVo parentVo,
                                      String domainCode,
                                      Map<String, List<Resource>> componentGroupMap,
                                      TreeQueryParams params) {
        List<Resource> components = componentGroupMap.get(domainCode);
        if (components == null) {
            return;
        }

        for (Resource component : components) {
            if (!isIndustry(component, params.getIndustryId())) {
                continue;
            }

            ComponentTreeVo leafVo = new ComponentTreeVo();
            leafVo.setId(component.getId());
            leafVo.setName(component.getName());
            leafVo.setIsLeaf(true);
            leafVo.setNum(1);
            leafVo.setComponentCount(1);
            leafVo.setChildren(new ArrayList<>());
            leafVo.setVersion(component.getVersion());
            leafVo.setResourceType(BeanUtil.toBean(component.getResourceType(), ResourceTreeVo.ResourceType.class));

            parentVo.getChildren().add(leafVo);
        }
    }

    /**
     * 判断是否属于指定行业
     */
    public static boolean isIndustry(Resource resource, String industryId) {
        if (StrUtil.isBlank(industryId)) {
            return true;
        }
        if (Objects.nonNull(resource.getIndustry())) {
            return Objects.equals(resource.getIndustry().getId(), industryId);
        }
        // 资源没有行业，检查是否是默认行业
        return BaseSourceConstants.DEFAULT_INDUSTRY.stream()
                .anyMatch(industry -> Objects.equals(industry.getId(), industryId));
    }
}