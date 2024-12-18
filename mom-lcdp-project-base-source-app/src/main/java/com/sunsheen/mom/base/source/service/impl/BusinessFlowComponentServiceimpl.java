package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.repository.PageFlowComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.BusinessFlowComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BusinessFlowComponentServiceimpl implements BusinessFlowComponentService {

	private final ResourceRepository resourceRepository;

	@Override
	public Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String pid = limitDto.getId();
		String vagueName = limitDto.getName();
		List<Resource> leaf;
		if (StrUtil.isNotEmpty(pid)) {
			leaf = resourceRepository.findByBucket(ResourceTypeEnums.businessFlowComponent.name());
			if (StrUtil.isNotEmpty(vagueName)) {
				leaf = leaf.stream().filter(r -> r.getName().contains(vagueName)).toList();
			}
		} else if (StrUtil.isNotEmpty(vagueName)) {
			leaf = resourceRepository.findByNameLike(vagueName);
		} else {
			leaf = resourceRepository.findByBucket(ResourceTypeEnums.businessFlowComponent.name());
		}
		int count = leaf.size();
		leaf = leaf.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
		List<PageFlowComponentVo> result = new ArrayList<>();
		for (Resource r : leaf) {
			PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
			pageFlowComponentVo.setResource(r);
			result.add(pageFlowComponentVo);
		}
		return Restful.<List<PageFlowComponentVo>>builder().count(count).data(result).build();
	}

	@Override
	public Restful<ComponentTreeVo> tree() {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		componentTreeVo.setChildren(findChildren("-1"));
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).count(componentTreeVo.getComponentCount()).build();
	}

	private List<ComponentTreeVo> findChildren(String pid) {
		List<ComponentTreeVo> result = new ArrayList<>();
		List<Resource> children = resourceRepository.findByBucket(ResourceTypeEnums.businessFlowComponent.name());
		for (Resource c : children) {
			ComponentTreeVo componentTreeVo = new ComponentTreeVo();
			componentTreeVo.setId(c.getId());
			componentTreeVo.setParentId(pid);
			componentTreeVo.setName(c.getName());
			componentTreeVo.setChildren(new ArrayList<>());
			componentTreeVo.setNum(componentTreeVo.getChildren().size());
			componentTreeVo.setIsLeaf(CollUtil.isEmpty(componentTreeVo.getChildren()));
			componentTreeVo.setComponentCount(componentTreeVo.getIsLeaf()? 1 : componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			result.add(componentTreeVo);
		}
		return result;
	}

	@Override
	public Restful<?> edit(String id, String name, String description) {
		Optional<Resource> byId = resourceRepository.findById(id);
		if (byId.isEmpty()) {return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();}
		Resource pageFlowComponent = byId.get();
		pageFlowComponent.setName(Optional.ofNullable(name).orElse(pageFlowComponent.getName()));
		pageFlowComponent.setDescription(Optional.ofNullable(description).orElse(pageFlowComponent.getDescription()));
		resourceRepository.save(pageFlowComponent);
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<PageFlowComponentVo> findDetails(String id) {
		Optional<Resource> byId = resourceRepository.findById(id);
		if (byId.isEmpty()) {return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();}
		Resource resource = byId.get();
		PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
		pageFlowComponentVo.setResource(resource);
		pageFlowComponentVo.setMethodName(resource.getName());
		return Restful.<PageFlowComponentVo>builder().data(pageFlowComponentVo).build();
	}

	@Override
	public Restful<List<Resource>> findAll() {
		List<Resource> all = resourceRepository.findByBucket(ResourceTypeEnums.businessFlowComponent.name());
		return Restful.<List<Resource>>builder().data(all).count(all.size()).build();
	}
}
