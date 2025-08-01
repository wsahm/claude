package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.base.source.repository.PageFlowComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.PageFlowComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.TransformUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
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


	private final StorageStrategy storageStrategy;

	private final ResourceRepository resourceRepository;

	private final ResourceTypeRepository resourceTypeRepository;
	private final IamService iamService;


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

	private List<ComponentTreeVo> findChildren(String pCode, List<Resource> resources) {
		List<ComponentTreeVo> result = new ArrayList<>();

		ResourceType resourceType = resourceTypeRepository.findByCode(pCode);
		List<ResourceType> secondResourceTypes = resourceTypeRepository.findByParent(resourceType);

		if (CollUtil.isEmpty(secondResourceTypes)) {
			List<Resource> pageComponent = resources.stream().filter(r -> r.getResourceType().getCode().equals(pCode))
					.toList();
			for (Resource r : pageComponent) {
				ComponentTreeVo componentTreeVo = new ComponentTreeVo();
				componentTreeVo.setId(r.getId());
				componentTreeVo.setName(r.getName());
				componentTreeVo.setParentId(r.getResourceType().getCode());
				componentTreeVo.setNum(0);
				componentTreeVo.setComponentCount(1);
				componentTreeVo.setIsLeaf(true);
				result.add(componentTreeVo);
			}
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
			componentTreeVo.setComponentCount(
					componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
			result.add(componentTreeVo);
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
				.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageCombineComponent.name());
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
}
