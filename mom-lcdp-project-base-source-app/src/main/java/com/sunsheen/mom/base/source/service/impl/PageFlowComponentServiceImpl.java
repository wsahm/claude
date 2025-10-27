package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.QueryReferenceDto;
import com.sunsheen.mom.base.source.pojo.query.ResourceDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PageFlowComponentServiceImpl implements PageFlowComponentService {


	private final StorageStrategy storageStrategy;

	private final ResourceRepository resourceRepository;

	private final ResourceTypeRepository resourceTypeRepository;
	private final IamService iamService;
    private final ReferenceRepository referenceRepository;


	@Override
	public Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String pid = limitDto.getId();
		String vagueName = limitDto.getName();
		List<Resource> leaf;
		if (StrUtil.isNotEmpty(pid)) {
            ResourceType type = resourceTypeRepository.findByCode(pid);
            if (Objects.nonNull(type)) {
                leaf = findLeaf(pid);
            }else {
                Resource resource = resourceRepository.findById(pid).orElse(null);
                leaf = findResourceLeaf(resource);
            }
            if (StrUtil.isNotEmpty(vagueName)) {
                leaf = leaf.stream().filter(r -> r.getName().contains(vagueName)).toList();
            }
		} else if (StrUtil.isNotEmpty(vagueName)) {
			leaf = resourceRepository.findAllByNameLikeAndBucketOrderByUpdateTimeDesc('%' + vagueName + '%',
					ResourceTypeEnums.pageFlowComponent.name());
		} else {
			leaf = resourceRepository
					.findAllByBucketOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlowComponent.name());
		}
		int count = leaf.size();
		leaf = leaf.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
		List<PageFlowComponentVo> vos = new ArrayList<>();
		for (Resource resource : leaf) {
			PageFlowComponentVo vo = transform(resource);
			vos.add(vo);
		}
		return Restful.<List<PageFlowComponentVo>>builder().count(count).data(vos).build();
	}

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(findChildren(ResourceTypeEnums.pageFlowComponent.name(),
				resourceRepository.findAllByBucketOrderByUpdateTimeDesc(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue())));
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
	}
    private List<Resource> findResourceLeaf(Resource resource) {
        List<Resource> result = new ArrayList<>();
        if (Objects.isNull(resource)) {
            return result;
        }
        if (BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(resource.getBucket())) {
            result.add(resource);
            return result;
        }
        if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
            List<Reference> child = referenceRepository.findByParent(resource);
            for (Reference reference : child) {
                result.addAll(findResourceLeaf(reference.getResource()));
            }
            if (resource.getCode().equals(BaseSourceConstants.OTHER_DOMAIN_CODE)) {
                result.addAll(resourceRepository.findAllByDomainCodeIsNullAndResourceType_Code(ResourceTypeEnums.pageFlowSystemComponent.name()));
            }
            return result;
        }
        return resourceRepository.findAllByDomainCodeAndBucket(resource.getCode(), BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue());
    }

	private List<Resource> findLeaf(String pCode) {
		List<ResourceType> children = resourceTypeRepository.findByParent_code(pCode);
		if (children.isEmpty()) {
			return resourceRepository.findAllByResourceType_code(pCode);
		} else {
			List<Resource> result = new ArrayList<>();
			for (ResourceType c : children) {
				result.addAll(findLeaf(c.getCode()));
			}
			return result;
		}
	}

    private ComponentTreeVo transformTreeVo(ResourceDto resource) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId(resource.getId());
        componentTreeVo.setName(resource.getName());
        componentTreeVo.setIsLeaf(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(resource.getBucket()));
        componentTreeVo.setNum(0);
        componentTreeVo.setComponentCount(1);
        componentTreeVo.setChildren(new ArrayList<>());
        ResourceTreeVo.ResourceType type = new ResourceTreeVo.ResourceType();
        type.setId(resource.getResourceType().getId());
        type.setCode(resource.getResourceType().getCode());
        type.setName(resource.getResourceType().getName());
        componentTreeVo.setResourceType(type);
        return componentTreeVo;
	}

	private List<ComponentTreeVo> findChildren(String pCode, List<Resource> resources) {
		List<ComponentTreeVo> result = new ArrayList<>();
		ResourceType resourceType = resourceTypeRepository.findByCode(pCode);
		List<ResourceType> secondResourceTypes = resourceTypeRepository.findByParent(resourceType);
		if (CollUtil.isEmpty(secondResourceTypes)) {
			List<Resource> pageComponent = resources.stream().filter(r -> r.getResourceType().getCode().equals(pCode)).toList();
            if (!ResourceTypeEnums.pageFlowSystemComponent.name().equals(pCode)) {
                for (Resource r : pageComponent) {
                    ResourceDto resourceDto = BeanUtil.copyProperties(r, ResourceDto.class);
                    result.add(transformTreeVo(resourceDto));
                }
                return result;
            }
            // 找这些页面逻辑流的父级
//            List<String> pageFlowIds = pageComponent.stream().map(Resource::getId).distinct().toList();
            // 记录没有父级的页面逻辑流
            Map<String, Resource> noParentPageFlow = pageComponent.stream().collect(Collectors.toMap(Resource::getId, Function.identity()));
            List<QueryReferenceDto> references = referenceRepository.findParentByResourceTypeCode(pCode);
//            List<Reference> references = referenceRepository.findByResource_idIn(pageFlowIds);
            // 这里是页面
            Map<String, List<QueryReferenceDto>> pageMap = references.stream()
                    .filter(item -> Objects.nonNull(item.getParent()) && StrUtil.isNotBlank(item.getParent().getId()))
                    .collect(Collectors.groupingBy(item -> item.getParent().getId()));
            Map<String, ResourceDto> noParentPage = references.stream()
                    .filter(item -> Objects.nonNull(item.getParent()) && StrUtil.isNotBlank(item.getParent().getId()))
                    .collect(Collectors.toMap(item -> item.getParent().getId(), QueryReferenceDto::getParent, (k1, k2) -> k1));
            // 在寻找页面的父级
            List<QueryReferenceDto> unitRef = referenceRepository.findParentByResourceIdIn(pageMap.keySet());
//            List<Reference> unitRef = referenceRepository.findByResource_idIn(pageMap.keySet());
            Map<String, List<QueryReferenceDto>> unit = unitRef.stream().filter(item -> Objects.nonNull(item.getParent()) && StrUtil.isNotBlank(item.getParent().getId())).collect(Collectors.groupingBy(item -> item.getParent().getId()));
            // 组装树结构
            unit.forEach((k,v) -> {
                ResourceDto resource =v.getFirst().getParent();
                if (!ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode())) {
                    return;
                }
                ComponentTreeVo componentTreeVo = transformTreeVo(resource);
                List<ComponentTreeVo> unitChild = v.stream().filter(item -> {
                    return noParentPage.containsKey(item.getResource().getId());
                }).map(page -> {
                    ComponentTreeVo pageComp = transformTreeVo(page.getResource());
                    List<ComponentTreeVo> pageChild = pageMap.get(page.getResource().getId()).stream().filter(item -> {
                        return noParentPageFlow.containsKey(item.getResource().getId());
                    }).map(pageFlow -> {
                        ComponentTreeVo pageFlowComp = transformTreeVo(pageFlow.getResource());
                        noParentPageFlow.remove(pageFlow.getResource().getId());
                        return pageFlowComp;
                    }).toList();
                    pageComp.setChildren(pageChild);
                    pageComp.setNum(componentTreeVo.getChildren().size());
                    pageComp.setComponentCount(pageComp.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
                    noParentPage.remove(page.getResource().getId());
                    return pageComp;
                }).toList();
                componentTreeVo.setChildren(unitChild);
                componentTreeVo.setNum(componentTreeVo.getChildren().size());
                componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
                result.add(componentTreeVo);
            });
            // 处理没有父级页面逻辑流
            handlerNoParentPageFlow(result, noParentPage, pageMap, noParentPageFlow);
            return result;
        }
		for (ResourceType c : secondResourceTypes) {
			ComponentTreeVo componentTreeVo = new ComponentTreeVo();
			componentTreeVo.setId(c.getCode());
			componentTreeVo.setName(c.getName());
			componentTreeVo.setParentId(c.getParent().getCode());
			componentTreeVo.setIsLeaf(false);
			componentTreeVo.setChildren(findChildren(c.getCode(), resources));
			componentTreeVo.setNum(componentTreeVo.getChildren().size());
			componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			result.add(componentTreeVo);
		}
		return result;
	}

    /**
     * 处理没有父级页面逻辑流
     * @param result
     * @param noParentPage
     * @param noParentPageFlow
     */
    private void handlerNoParentPageFlow(List<ComponentTreeVo> result, Map<String, ResourceDto> noParentPage,
                                         Map<String, List<QueryReferenceDto>> pageMap, Map<String, Resource> noParentPageFlow) {
        List<ComponentTreeVo> noParentChild = noParentPageFlow.values().stream().map(item -> {
            ResourceDto dto = new ResourceDto();
            dto.setId(item.getId());
            dto.setName(item.getName());
            dto.setCode(item.getCode());
            dto.setBucket(item.getBucket());
            dto.setResourceType(item.getResourceType());
            dto.setVersion(item.getVersion());
            dto.setEnabled(item.getEnabled());
            return transformTreeVo(dto);
        }).toList();
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("其它");
        componentTreeVo.setIsLeaf(false);
        List<ComponentTreeVo> child = noParentPage.values().stream().filter(item -> {
            return !ResourceTypeEnums.sceneUnit.name().equals(item.getResourceType().getCode());
        }).map(page -> {
            ComponentTreeVo pageComp = transformTreeVo(page);
            List<ComponentTreeVo> pageChild = pageMap.get(page.getId()).stream().filter(item -> {
                return noParentPageFlow.containsKey(item.getResource().getId());
            }).map(pageFlow -> {
                ComponentTreeVo pageFlowComp = transformTreeVo(pageFlow.getResource());
                noParentPageFlow.remove(pageFlow.getResource().getId());
                return pageFlowComp;
            }).toList();
            pageComp.setChildren(pageChild);
            pageComp.setNum(pageComp.getChildren().size());
            pageComp.setComponentCount(pageComp.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
            return pageComp;
        }).collect(Collectors.toList());
        // 没有父级的逻辑流归类到其它中
        ComponentTreeVo pageTree = new ComponentTreeVo();
        pageTree.setId("-2");
        pageTree.setName("其它");
        pageTree.setIsLeaf(false);
        pageTree.setChildren(noParentPageFlow.values().stream().map(item -> {
            ResourceDto resourceDto = BeanUtil.copyProperties(item, ResourceDto.class);
            return transformTreeVo(resourceDto);
        }).toList());
        pageTree.setNum(pageTree.getChildren().size());
        pageTree.setComponentCount(pageTree.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        child.add(pageTree);
        componentTreeVo.setChildren(child);
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        result.add(componentTreeVo);
    }

    @Override
	public Restful<?> edit(String id, String name, String description) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.builder().msg("没有该页面逻辑流构件！").build();
		}
		Resource resource = optional.get();
		resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
		resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
		resourceRepository.save(resource);

		File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
		PageFlowMetadata metadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
		metadata.getMeta().setName(resource.getName());
		metadata.getMeta().setDescribe(resource.getDescription());
		FileUtil.writeString(metadata, file);
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<?> findDetails(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.builder().msg("没有该页面组件！").build();
		}
		Resource resource = optional.get();
		PageFlowComponentVo vo = transform(resource);

		// 获取版本
		List<Resource> list = resourceRepository.findAllByCode(resource.getCode());
		vo.setVersionList(list);

		if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
			vo.setUploader(BaseSourceConstants.DEFAULT_USER);
			return Restful.okWithData(vo);
		}
		IamAccountDto dto = iamService.getUserById(resource.getCreator());
		if (Objects.nonNull(dto)) {
			vo.setUploader(dto.getName());
		}
		return Restful.builder().data(vo).build();
	}

	private PageFlowComponentVo transform(Resource resource) {
		PageFlowComponentVo vo = new PageFlowComponentVo();
		vo.setResource(resource);
//		File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
//		PageFlowMetadata metadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
//		vo.setSource(metadata.getSource());
		return vo;
	}


	@Override
	public Restful<?> findAll() {
		List<Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlowSystemComponent.name());
		List<PageFlowComponentVo> data = new ArrayList<>();
		for (Resource resource : resources) {
			PageFlowComponentVo vo = transform(resource);
			data.add(vo);
		}
		return Restful.builder().data(data).count(data.size()).build();
	}

	@Override
	public ResponseEntity<?> findBaseJs() {
		File file = storageStrategy.getFile(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), "base.js");
		FileSystemResource fileSystemResource = new FileSystemResource(file);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.CONTENT_DISPOSITION, "inline;filename=\"base.js\"").body(fileSystemResource);
	}

    @Override
    public Restful<ComponentTreeVo> treeByDomain() {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        componentTreeVo.setChildren(findChildren());
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.okWithData(componentTreeVo);
    }


    private List<ComponentTreeVo> findChildren() {
        List<ComponentTreeVo> result = new ArrayList<>();
        // 业务构件
        ComponentTreeVo bizComponent = new ComponentTreeVo();
        bizComponent.setId(ResourceTypeEnums.pageFlowSystemComponent.name());
        bizComponent.setName(ResourceTypeEnums.pageFlowSystemComponent.getValue());
        bizComponent.setIsLeaf(false);
        bizComponent.setParentId("-1");
        List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository, ResourceTypeEnums.pageFlowSystemComponent, new TreeQueryParams(BaseSourceConstants.DEFAULT_INDUSTRY.getLast().getId()));
        bizComponent.setChildren(domainTree);
        result.add(bizComponent);
        bizComponent.setNum(bizComponent.getChildren().size());
        bizComponent.setComponentCount(bizComponent.getIsLeaf()?1:bizComponent.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        // 基础构件
        ComponentTreeVo baseComponent = new ComponentTreeVo();
        baseComponent.setId(ResourceTypeEnums.pageFlowBaseComponent.name());
        baseComponent.setName(ResourceTypeEnums.pageFlowBaseComponent.getValue());
        baseComponent.setIsLeaf(false);
        baseComponent.setParentId("-1");
        List<Resource> list = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.pageFlowBaseComponent.name());
        baseComponent.setChildren(toComponentTreeVo(list));
        baseComponent.setNum(baseComponent.getChildren().size());
        baseComponent.setComponentCount(baseComponent.getIsLeaf()?1:baseComponent.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        result.add(baseComponent);
        return result;
    }

    private List<ComponentTreeVo> toComponentTreeVo(List<Resource> list) {
        if (list == null) {
            return Collections.emptyList();
        }
        return list.stream().map(resource -> {
            ComponentTreeVo componentTreeVo = new ComponentTreeVo();
            componentTreeVo.setId(resource.getId());
            componentTreeVo.setName(resource.getName());
            componentTreeVo.setIsLeaf(true);
            componentTreeVo.setParentId(resource.getResourceType().getId());
            componentTreeVo.setNum(1);
            componentTreeVo.setComponentCount(1);
            componentTreeVo.setChildren(new ArrayList<>());
            componentTreeVo.setVersion(resource.getVersion());
            componentTreeVo.setResourceType(BeanUtil.toBean(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
            return componentTreeVo;
        }).collect(Collectors.toList());
    }


}
