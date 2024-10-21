package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.PageFlowComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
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

	private final ResourceRepository resourceRepository;

	private final PageFlowComponentRepository pageFlowComponentRepository;

	private final ComponentGroupRepository componentGroupRepository;

	private final StorageStrategy storageStrategy;

	@Override
	public Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto) {
		int page = Math.max(limitDto.getPage() - 1, 0);
		int limit = limitDto.getLimit();
		String pid = limitDto.getId();
		String vagueName = limitDto.getName();
		List<Resource> leaf;
		if (StrUtil.isNotEmpty(pid)) {
			leaf = findLeaf(pid);
			if (StrUtil.isNotEmpty(vagueName)) {
				leaf = leaf.stream().filter(r -> r.getName().contains(vagueName)).toList();
			}
		} else if (StrUtil.isNotEmpty(vagueName)) {
			leaf = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + vagueName + '%', ResourceTypeEnums.pageFlowComponent.name());
		} else {
			leaf = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlowComponent.name());
		}
		int count = leaf.size();
		leaf = leaf.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
		List<PageFlowComponentVo> result = new ArrayList<>();
		for (Resource r : leaf) {
			PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
			pageFlowComponentVo.setResource(r);
			pageFlowComponentVo.handler(r.getParameterAndReturn());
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
		componentTreeVo.setChildren(findChildren("-1", resourceRepository.findAllByResourceType_code(ResourceTypeEnums.pageFlowComponent.name())));
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
		return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
	}

	private List<Resource> findLeaf(String pid) {
		List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "pageflow");
		if (children.isEmpty()) {
			return resourceRepository.findByComponentParentId(pid);
		} else {
			List<Resource> result = new ArrayList<>();
			for (ComponentGroup c : children) {
				result.addAll(findLeaf(c.getId()));
			}
			return result;
		}
	}

	private List<ComponentTreeVo> findChildren(String pid, List<Resource> resources) {
		List<ComponentTreeVo> result = new ArrayList<>();
		List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "pageflow");
		if (children.isEmpty()) {
			List<Resource> pageComponent = resources.stream().filter(r -> null != r.getComponentParentId() && r.getComponentParentId().equals(pid)).toList();
			for (Resource r : pageComponent) {
				ComponentTreeVo componentTreeVo = new ComponentTreeVo();
				componentTreeVo.setId(r.getId());
				componentTreeVo.setName(r.getName());
				componentTreeVo.setParentId(r.getComponentParentId());
				componentTreeVo.setNum(0);
				componentTreeVo.setComponentCount(1);
				componentTreeVo.setIsLeaf(true);
				result.add(componentTreeVo);
			}
		} else {
			for (ComponentGroup c : children) {
				ComponentTreeVo componentTreeVo = new ComponentTreeVo();
				componentTreeVo.setId(c.getId());
				componentTreeVo.setName(c.getName());
				componentTreeVo.setParentId(c.getPid());
				componentTreeVo.setIsLeaf(false);
				componentTreeVo.setChildren(findChildren(c.getId(), resources));
				componentTreeVo.setNum(componentTreeVo.getChildren().size());
				componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
				result.add(componentTreeVo);
			}
		}
		return result;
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
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<PageFlowComponentVo> findDetails(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();
		}
		Resource resource = optional.get();
		PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
		pageFlowComponentVo.setResource(resource);
		pageFlowComponentVo.handler(resource.getParameterAndReturn());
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
