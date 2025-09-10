package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.service.ServiceComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.ComponentUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service
public class ServiceComponentServiceImpl implements ServiceComponentService {

	@Autowired
	public StorageStrategy storageStrategy;

	@Autowired
	private ResourceRepository resourceRepository;
	@Autowired
	private ResourceTypeRepository resourceTypeRepository;
	@Autowired
	private ResourceService resourceService;
	@Autowired
	private ReferenceRepository referenceRepository;
    @Autowired
    private IamService iamService;

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(findChildren());
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
	}

	private List<ComponentTreeVo> findChildren() {
		List<ComponentTreeVo> result = new ArrayList<>();
		// 业务构件
		ComponentTreeVo bizComponent = new ComponentTreeVo();
		bizComponent.setId("-2");
		bizComponent.setName("业务构件");
		bizComponent.setIsLeaf(false);
		bizComponent.setParentId("-1");
		bizComponent.setChildren(handlerChildren(resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name())));
		result.add(bizComponent);
		bizComponent.setNum(bizComponent.getChildren().size());
		bizComponent.setComponentCount(bizComponent.getIsLeaf()?1:bizComponent.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		// 基础构件
		ComponentTreeVo baseComponent = new ComponentTreeVo();
		baseComponent.setId("-3");
		baseComponent.setName("基础构件");
		baseComponent.setIsLeaf(false);
		baseComponent.setParentId("-1");
		List<Reference> children = referenceRepository.findByParentIdIsNullAndResourceTypeCode(ResourceTypeEnums.componentType.name());
		baseComponent.setChildren(handlerChildren(children.stream().map(Reference::getResource).toList()));
		baseComponent.setNum(baseComponent.getChildren().size());
		baseComponent.setComponentCount(baseComponent.getIsLeaf()?1:baseComponent.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		result.add(baseComponent);
		return result;
	}

	private List<ComponentTreeVo> handlerChildren(List<Resource> resources) {
		List<ComponentTreeVo> result = new ArrayList<>();
		if (resources == null || resources.isEmpty()) {
			return result;
		}
		Map<String, List<Reference>> groupMap = referenceRepository.findByParentIn(resources).stream().collect(Collectors.groupingBy(v -> v.getParent().getId()));
		for (Resource resource : resources) {
			if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.serviceAssemble.name()) &&
					!resource.getResourceType().getCode().equals(ResourceTypeEnums.componentType.name()) &&
					!resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name()) &&
					!resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
				continue;
			}
			ComponentTreeVo component = new ComponentTreeVo();
			component.setId(resource.getId());
			component.setName(resource.getName());
			if (Objects.nonNull(groupMap.get(resource.getId()))) {
				List<Resource> children = groupMap.get(resource.getId()).stream().map(Reference::getResource).toList();
				component.setChildren(handlerChildren(children));
			}else {
				component.setChildren(new ArrayList<>());
			}
			component.setIsLeaf(resource.getResourceType().getCode().equals(ResourceTypeEnums.serviceAssemble.name()));
			component.setNum(component.getChildren().size());
			component.setComponentCount(component.getIsLeaf()?1:component.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			result.add(component);
		}
		return result;
	}

	@Override
	public Restful<?> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String vagueName = limitDto.getName();
		Specification<com.sunsheen.mom.base.source.pojo.entity.Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
			List<Predicate> list = new ArrayList<>();
			Predicate typeCode = criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.serviceAssemble.name());
			list.add(typeCode);
			if (StrUtil.isNotEmpty(limitDto.getType())) {
				List<String> data = new ArrayList<>();
				// todo 临时写的，需要优化，性能很差
				List<ResourceTypeEnums> needTypes = List.of(ResourceTypeEnums.domain, ResourceTypeEnums.serviceAssemble, ResourceTypeEnums.componentType, ResourceTypeEnums.subDomain);
				if ("-2".equals(limitDto.getType())) {
					List<String> ids = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name()).stream().map(i -> i.getId()).toList();
					for (String id : ids) {
						data.addAll(resourceService.getAllChildResourceTypeIds(id, needTypes).getData());
					}
				}else if ("-3".equals(limitDto.getType())) {
					List<Reference> children = referenceRepository.findByParentIdIsNullAndResourceTypeCode(ResourceTypeEnums.componentType.name());
					List<String> ids = children.stream().map(item -> item.getResource().getId()).toList();
					for (String id : ids) {
						data.addAll(resourceService.getAllChildResourceTypeIds(id, needTypes).getData());
					}
				}else {
					data.addAll(resourceService.getAllChildResourceTypeIds(limitDto.getType(), needTypes).getData());
				}
				Predicate predicate = root.get("id").in(data);
				list.add(predicate);
			}
			if (StrUtil.isNotEmpty(vagueName)) {
				list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
			}
			if (StrUtil.isNotEmpty(limitDto.getId())) {
				list.add(criteriaBuilder.equal(root.get("id"), limitDto.getId()));
			}
			return criteriaBuilder.and(list.toArray(new Predicate[0]));
		};
		Page<?> leaf = resourceRepository.findAll(specification, PageRequest.of(page, limit));

		return Restful.builder().count((int) leaf.getTotalElements()).data(leaf.getContent()).build();
	}

	@Override
	public Restful<?> find(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.ok("");
		}
		Resource resource = optional.get();
		if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
			resource.setCreator(BaseSourceConstants.DEFAULT_USER);
			return Restful.okWithData(resource);
		}
		IamAccountDto dto = iamService.getUserById(resource.getCreator());
		if (Objects.nonNull(dto)) {
			resource.setCreator(dto.getName());
		}
		return Restful.builder().data(resource).msg("获取成功").build();
	}

	@Override
	public Restful<?> update(ResourceVo resource) {
		Optional<com.sunsheen.mom.base.source.pojo.entity.Resource> byId = resourceRepository.findById(resource.getId());
		if (byId.isEmpty()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();
		}
		com.sunsheen.mom.base.source.pojo.entity.Resource b = byId.get();
		if (StrUtil.isNotBlank(resource.getName())) {
			b.setName(resource.getName());
		}
		if (StrUtil.isNotBlank(resource.getDescription())) {
			b.setDescription(resource.getDescription());
		}
		resourceRepository.save(b);
		return Restful.ok("更新成功");
	}


}
