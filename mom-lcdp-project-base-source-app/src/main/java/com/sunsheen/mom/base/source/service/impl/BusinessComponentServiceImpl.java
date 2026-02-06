package com.sunsheen.mom.base.source.service.impl;

import java.io.File;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.hutool.core.codec.Base64;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.service.BusinessComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;

import jakarta.annotation.Resource;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service
public class BusinessComponentServiceImpl implements BusinessComponentService {

	@Resource
	public StorageStrategy storageStrategy;

	@Resource
	private ResourceRepository resourceRepository;
	@Resource
	private ResourceTypeRepository resourceTypeRepository;
	@Resource
	private ResourceService resourceService;
	@Resource
	private ReferenceRepository referenceRepository;
    @Resource
    private IamService iamService;

	@Override
	public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> map = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.businessComponent.name())
				.stream().collect(Collectors.toMap(com.sunsheen.mom.base.source.pojo.entity.Resource::getId, Function.identity()));
		componentTreeVo.setChildren(getChildren(resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name()), params, map));
		// 没有父级的则给到临时里面去
		if (!map.isEmpty()) {
			List<ComponentTreeVo> list = map.values().stream().map(it -> {
				ComponentTreeVo vo = new ComponentTreeVo();
				vo.setIsLeaf(true);
				vo.setNum(0);
				vo.setComponentCount(1);
				vo.setName(it.getName());
				vo.setChildren(new ArrayList<>());
				vo.setId(it.getId());
				return vo;
			}).toList();
			Optional<ComponentTreeVo> first = componentTreeVo.getChildren().stream().filter(it -> it.getName().equals(BaseSourceConstants.OTHER_DOMAIN_NAME)).findFirst();
			first.ifPresent(treeVo -> {
				treeVo.getChildren().addAll(list);
				treeVo.setNum(treeVo.getChildren().size());
				treeVo.setComponentCount(treeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			});
		}
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
	}
	private List<ComponentTreeVo> getChildren(List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources, TreeQueryParams params,
											  Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> map) {
		List<ComponentTreeVo> result = new ArrayList<>();
		if (resources == null || resources.isEmpty()) {
			return result;
		}
		List<Reference> list = referenceRepository.findByResource_resourceType_codeAndParentIn(ResourceTypeEnums.businessComponent.name(), resources);
		Map<String, List<Reference>> groupMap = list.stream().collect(Collectors.groupingBy(v -> v.getParent().getId()));
		for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : resources) {
			if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()) &&
					!resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name()) &&
					!resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
				continue;
			}
			ComponentTreeVo component = new ComponentTreeVo();
			component.setId(resource.getId());
			component.setName(resource.getName());
			if (Objects.nonNull(groupMap.get(resource.getId()))) {
				List<com.sunsheen.mom.base.source.pojo.entity.Resource> children = groupMap.get(resource.getId()).stream().map(Reference::getResource).toList();
				component.setChildren(getChildren(children, params, map));
			}else {
				component.setChildren(new ArrayList<>());
				if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()) &&
						!resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name()) &&
						!resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
					continue;
				}
			}
			component.setIsLeaf(resource.getResourceType().getCode().equals(ResourceTypeEnums.businessComponent.name()));
			component.setNum(component.getChildren().size());
			component.setComponentCount(component.getIsLeaf()?1:component.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			// 叶子节点需要拿到该节点的图标
			if (component.getIsLeaf()) {
				map.remove(resource.getId());
			}
			if (component.getIsLeaf() && StrUtil.isNotBlank(resource.getIcon())) {
				File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
				if (file.exists()) {
					resource.setIcon(Base64.encode(FileUtil.readBytes(file)));
				}
			}
			result.add(component);
		}
		return result;
	}

	@Override
	public Restful<List<com.sunsheen.mom.base.source.pojo.entity.Resource>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String vagueName = limitDto.getName();
		Specification<com.sunsheen.mom.base.source.pojo.entity.Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
			List<Predicate> list = new ArrayList<>();
			Predicate typeCode = criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.businessComponent.name());
			list.add(typeCode);
			if (StrUtil.isNotEmpty(limitDto.getType())) {
				if (StrUtil.isNotEmpty(limitDto.getType())) {
					List<ResourceTypeEnums> needTypes = List.of(ResourceTypeEnums.domain, ResourceTypeEnums.businessComponent, ResourceTypeEnums.subDomain);
					List<String> data = resourceService.getAllChildResourceTypeIds(limitDto.getType(), needTypes).getData();
					Predicate predicate = root.get("id").in(data);
					list.add(predicate);
				}
			}
			if (StrUtil.isNotEmpty(vagueName)) {
				list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
			}
			if (StrUtil.isNotEmpty(limitDto.getId())) {
				list.add(criteriaBuilder.equal(root.get("id"), limitDto.getId()));
			}
			return criteriaBuilder.and(list.toArray(new Predicate[0]));
		};
		Page<com.sunsheen.mom.base.source.pojo.entity.Resource> leaf = resourceRepository.findAll(specification, PageRequest.of(page, limit));
		
		return Restful.<List<com.sunsheen.mom.base.source.pojo.entity.Resource>>builder()
				.count((int) leaf.getTotalElements()).data(leaf.getContent()).build();
	}

	@Override
	public Restful<?> find(String id) {
		Optional<com.sunsheen.mom.base.source.pojo.entity.Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.ok("");
		}
		com.sunsheen.mom.base.source.pojo.entity.Resource resource = optional.get();
		if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
			resource.setCreator(BaseSourceConstants.DEFAULT_USER);
			return Restful.okWithData(resource);
		}
		IamAccountDto dto = iamService.getUserById(resource.getCreator());
		if (Objects.nonNull(dto)) {
			resource.setCreator(dto.getName());
		}
		if (StrUtil.isBlank(resource.getIcon())) {
			return Restful.okWithData(resource);
		}
		File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
		if (file.exists()) {
			resource.setIcon(Base64.encode(FileUtil.readBytes(file)));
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

	@Override
	public Restful<?> findAll() {
		List<com.sunsheen.mom.base.source.pojo.entity.Resource> list = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.businessComponent.name());
		for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : list) {
			if (StrUtil.isBlank(resource.getIcon())) {
				continue;
			}
			File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
			if (file.exists()) {
				resource.setIcon(Base64.encode(FileUtil.readBytes(file)));
			}
		}
		return Restful.okWithData(list);
	}

}
