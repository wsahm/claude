package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.repository.PageFlowComponentRepository;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PageFlowComponentServiceImpl implements PageFlowComponentService {

	private final PageFlowComponentRepository pageFlowComponentRepository;

	private final StorageStrategy storageStrategy;

	@Override
	public Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String pid = limitDto.getId();
		String vagueName = limitDto.getName();
		List<PageFlowComponent> leaf;
		if (StrUtil.isNotEmpty(pid)) {
			leaf = findLeaf(pid);
			if (StrUtil.isNotEmpty(vagueName)) {
				leaf = leaf.stream().filter(r -> r.getTitle().contains(vagueName)).toList();
			}
		} else if (StrUtil.isNotEmpty(vagueName)) {
			leaf = pageFlowComponentRepository.findByTitleLike(vagueName);
		} else {
			leaf = pageFlowComponentRepository.findAll();
		}
		int count = leaf.size();
		leaf = leaf.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
		List<PageFlowComponentVo> result = new ArrayList<>();
		for (PageFlowComponent r : leaf) {
			PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
			pageFlowComponentVo.setResource(getResource(r));
			pageFlowComponentVo.handler(r.getArguments());
			result.add(pageFlowComponentVo);
		}
		return Restful.<List<PageFlowComponentVo>>builder().count(count).data(result).build();
	}

	private Resource getResource(PageFlowComponent p) {
		Resource resource = new Resource();
		resource.setName(p.getTitle());
		resource.setCode(p.getCode());
		resource.setDescription(p.getExplain());
		resource.setVersion("1.00");

		return resource;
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

	private List<PageFlowComponent> findLeaf(String pid) {
		List<PageFlowComponent> result = new ArrayList<>();
		List<PageFlowComponent> children = pageFlowComponentRepository.findByParentId(pid);
		for (PageFlowComponent c : children) {
			List<PageFlowComponent> temp;
			if (CollUtil.isEmpty(temp = findLeaf(c.getId()))) {
				result.add(c);
			} else {
				result.addAll(temp.stream().flatMap(t -> findLeaf(t.getId()).stream()).toList());
			}
		}
		return result;
	}

	private List<ComponentTreeVo> findChildren(String pid) {
		List<ComponentTreeVo> result = new ArrayList<>();
		List<PageFlowComponent> children = pageFlowComponentRepository.findByParentId(pid);
		for (PageFlowComponent c : children) {
			ComponentTreeVo componentTreeVo = new ComponentTreeVo();
			componentTreeVo.setId(c.getId());
			componentTreeVo.setParentId(pid);
			componentTreeVo.setName(c.getTitle());
			componentTreeVo.setChildren(findChildren(c.getId()));
			componentTreeVo.setNum(componentTreeVo.getChildren().size());
			componentTreeVo.setIsLeaf(CollUtil.isEmpty(componentTreeVo.getChildren()));
			componentTreeVo.setComponentCount(componentTreeVo.getIsLeaf()? 1 : componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			result.add(componentTreeVo);
		}
		return result;
	}

	@Override
	public Restful<?> edit(String id, String name, String description) {
		Optional<PageFlowComponent> byId = pageFlowComponentRepository.findById(id);
		if (byId.isEmpty()) {return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();}
		PageFlowComponent pageFlowComponent = byId.get();
		pageFlowComponent.setTitle(Optional.ofNullable(name).orElse(pageFlowComponent.getTitle()));
		pageFlowComponent.setExplain(Optional.ofNullable(description).orElse(pageFlowComponent.getExplain()));
		pageFlowComponentRepository.save(pageFlowComponent);
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<PageFlowComponentVo> findDetails(String id) {
		Optional<PageFlowComponent> byId = pageFlowComponentRepository.findById(id);
		if (byId.isEmpty()) {return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();}
		PageFlowComponent pageFlowComponent = byId.get();
		PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
		Resource resource = new Resource();
		resource.setId(pageFlowComponent.getId());
		resource.setName(pageFlowComponent.getTitle());
		resource.setCode(pageFlowComponent.getCode());
		resource.setDescription(pageFlowComponent.getExplain());
		resource.setEnabled("1");
		resource.setCreator("developer");
		resource.setWhenToUse(pageFlowComponent.getExplain());
		resource.setVersion("1.00");
		resource.setComponentParentId(pageFlowComponent.getParentId());
		resource.setBucket(ResourceTypeEnums.pageFlowComponent.name());
		resource.setBelong(pageFlowComponent.getParentId());
		resource.setUpdateTime(StrUtil.isBlank(pageFlowComponent.getUpdateTime())? System.currentTimeMillis() : Long.parseLong(pageFlowComponent.getUpdateTime()));
		pageFlowComponentVo.setResource(resource);
		pageFlowComponentVo.setMethodName(pageFlowComponent.getLabel());
		pageFlowComponentVo.handler(pageFlowComponent.getArguments());
		return Restful.<PageFlowComponentVo>builder().data(pageFlowComponentVo).build();
	}

	@Override
	public Restful<List<PageFlowComponent>> findAll() {
		List<PageFlowComponent> all = pageFlowComponentRepository.findAll();
		all.forEach(i -> i.setChildren(new ArrayList<>()));
		Map<String, PageFlowComponent> idToEntity = all.stream().collect(Collectors.toMap(PageFlowComponent::getId, i -> i));
		for (PageFlowComponent i : all) {
			if (null != idToEntity.get(i.getParentId())) {
				idToEntity.get(i.getParentId()).getChildren().add(i);
			}
		}
		List<PageFlowComponent> result = idToEntity.values().stream().filter(i -> "-1".equals(i.getParentId())).toList();
		return Restful.<List<PageFlowComponent>>builder().data(result).count(result.size()).build();
	}

	@Override
	public ResponseEntity<?> findBaseJs() {
		File file = storageStrategy.getFile(BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.toString(), "base.js");
		FileSystemResource fileSystemResource = new FileSystemResource(file);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.CONTENT_DISPOSITION, "inline;filename=\"base.js\"").body(fileSystemResource);
	}
}
