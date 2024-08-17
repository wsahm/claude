package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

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

	@Override
	public Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto) {
		int page = limitDto.getPage() - 1;
		int limit = limitDto.getLimit();
		int count = 0;
		List<Resource> resources;
		Page<Resource> pageResource;
		if (StrUtil.isEmpty(limitDto.getName())) {
			pageResource = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlowComponent.name(), PageRequest.of(page, limit));
		} else {
			pageResource = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + limitDto.getName() + '%', ResourceTypeEnums.pageFlowComponent.name(), PageRequest.of(page, limit));
		}
		count = (int) pageResource.getTotalElements();
		resources = pageResource.getContent();
		List<PageFlowComponentVo> result = new ArrayList<>();
		if (StrUtil.isNotEmpty(limitDto.getType())) {
			Map<String, List<Resource>> typeToList = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlowComponent.name()).stream().collect(Collectors.groupingBy(Resource::getTypeComponent));
			resources = typeToList.get(limitDto.getType());
			count = resources.size();
			resources = resources.subList(Math.min(page * limit, resources.size()), Math.min((page + 1) * limit, resources.size()));
		}
		for (Resource r : resources) {
			PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
			pageFlowComponentVo.setResource(r);
			pageFlowComponentVo.handler(r.getParameterAndReturn());
			result.add(pageFlowComponentVo);
		}
		return Restful.<List<PageFlowComponentVo>>builder().count(count).data(result).build();
	}

	@Override
	public Restful<Map<String, Integer>> tree() {
		List<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.pageFlowComponent.name());
		Map<String, Integer> result = new HashMap<>();
		for (Resource r : resources) {
			if (result.containsKey(r.getTypeComponent())) {
				result.put(r.getTypeComponent(), result.get(r.getTypeComponent()) + 1);
			} else {
				result.put(r.getTypeComponent(), 1);
			}
		}
		return Restful.<Map<String, Integer>>builder().data(result).build();
	}

	@Override
	public Restful<?> edit(String id, String name, String description) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {return Restful.builder().msg("没有该页面逻辑流构件！").build();}
		Resource resource = optional.get();
		resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
		resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
		resourceRepository.save(resource);
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<PageFlowComponentVo> findDetails(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {return Restful.<PageFlowComponentVo>builder().msg("没有该页面逻辑流组件！").build();}
		Resource resource = optional.get();
		PageFlowComponentVo pageFlowComponentVo = new PageFlowComponentVo();
		pageFlowComponentVo.setResource(resource);
		pageFlowComponentVo.handler(resource.getParameterAndReturn());
		return Restful.<PageFlowComponentVo>builder().data(pageFlowComponentVo).build();
	}
}
