package com.sunsheen.mom.base.source.service.impl;

import java.util.*;

import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.ReferenceService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.utils.ComponentUtil;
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

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(ComponentUtil.convertComponent(resourceRepository, ResourceTypeEnums.businessComponent.name(), resourceTypeRepository, referenceRepository));
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
	}

	@Override
	public Restful<?> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String vagueName = limitDto.getName();
		Specification<com.sunsheen.mom.base.source.pojo.entity.Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
			List<Predicate> list = new ArrayList<>();
			Predicate typeCode = criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.businessComponent.name());
			if (StrUtil.isNotEmpty(limitDto.getType())) {
				List<String> data = resourceService.getAllChildResourceTypeIds(limitDto.getType()).getData();
				Predicate predicate = root.get("resourceType").get("id").in(data);
				list.add(criteriaBuilder.or(typeCode, predicate));
			}else {
				list.add(typeCode);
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
		Optional<?> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.ok("");
		}
		return Restful.builder().data(optional.get()).msg("获取成功").build();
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
