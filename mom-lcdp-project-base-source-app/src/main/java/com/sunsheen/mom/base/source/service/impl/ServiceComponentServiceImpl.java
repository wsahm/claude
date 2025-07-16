package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.PropsUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.system.bizass.annotation.BixComponentPackage;
import com.sunsheen.jfids.system.bizass.annotation.Component;
import com.sunsheen.jfids.system.bizass.annotation.Params;
import com.sunsheen.jfids.system.bizass.annotation.Returns;
import com.sunsheen.jfids.system.bizass.core.ABaseComponent;
import com.sunsheen.mom.base.source.constants.MicroServiceConst;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentItem;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.BusinessComponentRepository;
import com.sunsheen.mom.base.source.repository.HotCountRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.BusinessComponentService;
import com.sunsheen.mom.base.source.service.ServiceComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.ComponentUtil;
import com.sunsheen.mom.base.source.utils.TransformUtil;
import com.sunsheen.mom.common.pojo.Restful;
import io.github.classgraph.*;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Service
public class ServiceComponentServiceImpl implements ServiceComponentService {

	@Resource
	public StorageStrategy storageStrategy;

	@Resource
	private ResourceRepository resourceRepository;
	@Resource
	private ResourceTypeRepository resourceTypeRepository;

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(ComponentUtil.convertComponent(resourceRepository, ResourceTypeEnums.serviceAssemble.name(), resourceTypeRepository));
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
			list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.serviceAssemble.name()));
			if (StrUtil.isNotEmpty(vagueName)) {
				list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
			}
			if (StrUtil.isNotEmpty(limitDto.getId())) {
				Predicate predicate = criteriaBuilder.or(criteriaBuilder.equal(root.get("id"), limitDto.getId()),
						criteriaBuilder.like(root.get("attachmentsValue"), "%" + limitDto.getId() + "%"));
				list.add(predicate);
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
