package com.sunsheen.mom.base.source.service.impl;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.metadata.factory.DomainMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DomainReferenceVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.StatisticsVo;
import com.sunsheen.mom.base.source.repository.IndustryRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.DomainService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DomainServiceImpl implements DomainService {

	private final ResourceRepository resourceRepository;

	private final ResourceTypeRepository resourceTypeRepository;

	private final ReferenceRepository referenceRepository;

	public final StorageStrategy storageStrategy;

	private final IndustryRepository industryRepository;

	private final Industry DEFAULT_INDUSTRY = new Industry("2", "国际标准", "1");
	private final ResourceService resourceService;

	@Override
	public Restful count(List<String> skip) {
		List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWith(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW);
		List<StatisticsVo> statisticsVos = resources.stream().map(resource -> {
			int totalSubResources = countSubResources(resource, skip);
			StatisticsVo statisticsVo = new StatisticsVo();
			statisticsVo.setId(resource.getId());
			statisticsVo.setCode(resource.getCode());
			statisticsVo.setName(resource.getName());
			statisticsVo.setCount(totalSubResources);
			return statisticsVo;
		}).toList();
		return Restful.builder().data(statisticsVos).build();
	}

	@Override
	public Restful tree(List<String> skip, String condition, Boolean onlyDomain) {
		List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWith(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW);
		List<ResourceTreeVo> resourceTreeVos = resources.stream().map(resource -> {
			List<ResourceTreeVo> sub = treeSubResources(resource, skip, condition, null, onlyDomain);
			ResourceTreeVo resourceTreeVo = transform(resource);
			resourceTreeVo.setCount(sub.size());
			resourceTreeVo.setChildren(sub);
			return resourceTreeVo;
		}).filter(i -> "1".equals(i.getIndustry().getId())).toList();
		return Restful.builder().data(resourceTreeVos).build();
	}

	@Override
	@Transactional
	public Restful create(Resource resource) {
		String belong = resource.getBelong();

		String accountId = TokenUtil.getTokenUserId();
		resource.setCreator(accountId);
		resource.setId(StrUtil.getPrimaryKey());
		resource.setBucket(BucketEnums.DOMAIN_BUCKET.toString());
		ResourceType resourceType = resourceTypeRepository.findByCode(resource.getResourceType().getCode());
		resource.setResourceType(resourceType);
		resource.setFileName(resource.getCode() + Constants.SUFFIX_DOMAIN_INFO);
		resource.setVersion("1.00");
		long now = System.currentTimeMillis();
		resource.setCreateTime(now);
		resource.setUpdateTime(now);
		resource = resourceRepository.save(resource);
		// 绑定父级
		Reference reference = new Reference();
		reference.setId(StrUtil.getPrimaryKey());
		reference.setResource(resource);
		if (StrUtil.isNotBlank(belong)) {
			Resource parent = resourceRepository.findById(belong).orElseThrow(() -> new DasException("父级业务域不存在"));
			reference.setParent(parent);
		}
		referenceRepository.save(reference);

		return Restful.builder().data(resource).msg("创建成功!").build();
	}

	@Override
	public Restful update(Resource resource) {
		if (!resourceRepository.existsById(resource.getId())) {
			return Restful.builder().code(1).msg("此业务域不存在").build();
		}
		Resource old = resourceRepository.findById(resource.getId()).get();
		//修改文件
		updChildren(resource, old);
		//更新数据库
		old.setCode(resource.getCode());
		old.setName(resource.getName());
		old.setDescription(resource.getDescription());
		old.setUpdateTime(System.currentTimeMillis());
		old = resourceRepository.save(old);
		return Restful.builder().data(old).msg("修改成功!").build();
	}

	@Override
	public Restful findReference(String id) {
		if (!resourceRepository.existsById(id)) {
			return Restful.builder().code(1).msg("此业务域不存在").build();
		}
		Resource resource = resourceRepository.findById(id).get();
		List<DomainReferenceVo> result = new ArrayList<>();
		result.addAll(findSceneReference(resource));
		result.addAll(findBelongReference(resource));
		return Restful.builder().data(result).msg("依赖关系检查成功!").build();
	}

	@Override
	public Restful delete(String id) {
		// 获取该业务域的详细信息
		Resource resource = resourceRepository.findById(id).orElseThrow(() -> new DasException("此业务域不存在"));
		// 是否存在与预设的业务域中，如果有不允许删除
		String domainInfo = ResourceUtil.readUtf8Str("data/" + Constants.DOMAIN_FILENAME);
		List<DomainMetadata> domainMetadataList = JSON.parseArray(domainInfo, DomainMetadata.class);
		Optional<DomainMetadata> optional = domainMetadataList.stream().filter(item -> item.getMeta().getCode().equals(resource.getCode())).findFirst();
		if (optional.isPresent()) {
			return Restful.builder().code(1).msg("此业务域为默认业务域，不允许删除").build();
		}
		resourceService.delete(id);
		return Restful.ok("删除成功");
	}

	@Override
	public Restful treeIndustry(List<String> skip, String condition, String id) {
		List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWithAndIndustry_Id(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW, id);
		List<ResourceTreeVo> resourceTreeVos = resources.stream().map(resource -> {
			List<ResourceTreeVo> sub = treeSubResources(resource, skip, condition, id, false);
			ResourceTreeVo resourceTreeVo = transform(resource);
			resourceTreeVo.setCount(sub.size());
			resourceTreeVo.setChildren(sub);
			return resourceTreeVo;
		}).toList();
		return Restful.builder().data(resourceTreeVos).build();
	}

	@Override
	public Restful<List<Industry>> getType() {
		return Restful.<List<Industry>>builder().data(industryRepository.findAll().stream().filter(i -> !"1".equals(i.getId())).toList()).build();
	}

	@Override
	public Restful findAll(ComponentLimitDto limitDto) {
		if (Objects.nonNull(limitDto.getLimit()) && Objects.nonNull(limitDto.getPage())) {
			PageRequest pageRequest = PageRequest.of(limitDto.getPage(), limitDto.getLimit());
			Page<Resource> data = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name(), pageRequest);
			return Restful.builder().count((int) data.getTotalElements()).data(data.getContent()).build();
		}
		List<Resource> list = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name());
		return Restful.builder().data(list).count(list.size()).build();
	}

	@Override
	public Restful classify() {
		List<Reference> list = referenceRepository.findByResourceResourceTypeCodeIn(List.of(ResourceTypeEnums.subDomain.name()));
		Map<String, List<Reference>> map = list.stream().collect(Collectors.groupingBy((reference) -> reference.getParent().getCode()));

		List<Reference> domains = referenceRepository.findByResourceResourceTypeCodeIn(List.of(ResourceTypeEnums.domain.name()));
		return Restful.okWithData(domains.stream().map(domain -> {
			ResourceTreeVo vo = new ResourceTreeVo();
			if (map.containsKey(domain.getResource().getCode())) {
				List<ResourceTreeVo> childrenList = map.get(domain.getResource().getCode()).stream().map(children -> {
					ResourceTreeVo childrenVo = new ResourceTreeVo();
					childrenVo.setCode(children.getResource().getCode());
					childrenVo.setName(children.getResource().getName());
					childrenVo.setId(children.getResource().getId());
					childrenVo.setDescription(children.getResource().getDescription());
					return childrenVo;
				}).toList();
				vo.setChildren(childrenList);
			}
			vo.setCode(domain.getResource().getCode());
			vo.setName(domain.getResource().getName());
			vo.setId(domain.getResource().getId());
			vo.setDescription(domain.getResource().getDescription());
			return vo;
		}).toList());
	}

	private List<DomainReferenceVo> findBelongReference(Resource resource) {
		List<Reference> references = referenceRepository.findByParent(resource);
		return references.stream().map(Reference::getResource).map(child -> {
			DomainReferenceVo domainReferenceVo = new DomainReferenceVo();
			domainReferenceVo.setCode(child.getCode());
			domainReferenceVo.setName(child.getName());
			domainReferenceVo.setReference("belong");
			return domainReferenceVo;
		}).toList();
	}

	private List<DomainReferenceVo> findSceneReference(Resource resource) {
		List<Resource> scenes = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.scene.name());
		return scenes.stream().flatMap(scene -> {
			List<DomainReferenceVo> domainReferenceVos = new ArrayList<>();
			String domainCode = resource.getCode();
			File file = storageStrategy.getFile(scene.getBucket(), scene.getCode(), scene.getVersion(), scene.getFileName());
			String text = IoUtil.read(FileUtil.getInputStream(file), CharsetUtil.CHARSET_UTF_8);
			SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
			String mainBizDomain = sceneMetadata.getReference().getMainBizDomain();
			if (domainCode.equals(mainBizDomain)) {
				DomainReferenceVo domainReferenceVo = new DomainReferenceVo();
				domainReferenceVo.setCode(scene.getCode());
				domainReferenceVo.setName(scene.getName());
				domainReferenceVo.setReference("mainBizDomain");
				domainReferenceVos.add(domainReferenceVo);
			}
			String belongDomain = sceneMetadata.getReference().getBelongDomain();
			if (domainCode.equals(belongDomain)) {
				DomainReferenceVo domainReferenceVo = new DomainReferenceVo();
				domainReferenceVo.setCode(scene.getCode());
				domainReferenceVo.setName(scene.getName());
				domainReferenceVo.setReference("belongDomain");
				domainReferenceVos.add(domainReferenceVo);
			}
			List<String> associateDomain = Optional.ofNullable(sceneMetadata.getReference().getAssociateDomain()).orElse(new ArrayList<>());
			if (associateDomain.contains(domainCode)) {
				DomainReferenceVo domainReferenceVo = new DomainReferenceVo();
				domainReferenceVo.setCode(scene.getCode());
				domainReferenceVo.setName(scene.getName());
				domainReferenceVo.setReference("associateDomain");
				domainReferenceVos.add(domainReferenceVo);
			}
			return domainReferenceVos.stream();
		}).toList();
	}

	private void updChildren(Resource resource, Resource old) {
		//如果没有修改code,则必须要进行文件修改
		if (!resource.getCode().equals(old.getCode())) {
			return;
		}
		updBelong(resource, old);
		updScene(resource.getCode(), old.getCode());
	}

	/**
	 * 处理场景文件中的关联域等信息
	 */
	private void updScene(String newDomainCode, String oldDomainCode) {
		List<Resource> scenes = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.scene.name());
		scenes.forEach(scene -> {
			boolean flag = false;
			File file = storageStrategy.getFile(scene.getBucket(), scene.getCode(), scene.getVersion(), scene.getFileName());
			String text = IoUtil.read(FileUtil.getInputStream(file), CharsetUtil.CHARSET_UTF_8);
			SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
			String mainBizDomain = sceneMetadata.getReference().getMainBizDomain();
			if (oldDomainCode.equals(mainBizDomain)) {
				sceneMetadata.getReference().setMainBizDomain(newDomainCode);
				flag = true;
			}
			String belongDomain = sceneMetadata.getReference().getBelongDomain();
			if (oldDomainCode.equals(belongDomain)) {
				sceneMetadata.getReference().setBelongDomain(belongDomain);
				flag = true;
			}
			List<String> associateDomain = Optional.ofNullable(sceneMetadata.getReference().getAssociateDomain()).orElse(new ArrayList<>());
			if (associateDomain.contains(oldDomainCode)) {
				// 删除 oldDomainCode
				associateDomain.remove(oldDomainCode);
				// 添加 newDomainCode
				associateDomain.add(newDomainCode);
				sceneMetadata.getReference().setAssociateDomain(associateDomain);
				flag = true;
			}
			if (flag) {
				String content = JSON.toJSONString(sceneMetadata);
				InputStream inputStream = IoUtil.toUtf8Stream(content);
				storageStrategy.uploadFile(inputStream, scene.getBucket(), scene.getCode(), scene.getVersion(), scene.getFileName());
			}
		});
	}

	/**
	 * 处理直系子集的文件中的belong
	 */
	private void updBelong(Resource resource, Resource old) {
		List<Reference> references = referenceRepository.findByParent(old);
		references.stream().map(Reference::getResource).filter(child -> !ResourceTypeEnums.subDomain.name().equals(child.getResourceType().getCode())).forEach(child -> {
			File file = storageStrategy.getFile(old.getBucket(), old.getCode(), old.getVersion(), old.getFileName());
			String text = IoUtil.read(FileUtil.getInputStream(file), CharsetUtil.CHARSET_UTF_8);
			if (ResourceTypeEnums.scene.name().equals(child.getResourceType().getCode())) {
				SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
				sceneMetadata.getReference().setBelong(resource.getCode());
			}
		});
	}


	private List<ResourceTreeVo> treeSubResources(Resource resource, List<String> skip, String condition, String id, Boolean onlyDomain) {
		List<Reference> references = referenceRepository.findByParent(resource);
		if (StrUtil.isNotBlank(id)) {
			references = references.stream().filter(r -> null != r.getResource().getIndustry() && id.equals(r.getResource().getIndustry().getId())).toList();
		} else {
			references = references.stream().filter(r -> null == r.getResource().getIndustry() || "1".equals(r.getResource().getIndustry().getId())).toList();
		}
		return references.stream().flatMap(reference -> {
			Resource subResource = reference.getResource();
			String typeCode = subResource.getResourceType().getCode();
			if (onlyDomain.booleanValue()) {
				if (ResourceTypeEnums.domain.name().equals(typeCode) || ResourceTypeEnums.subDomain.name().equals(typeCode)) {
					ResourceTreeVo subResourceTreeVo = transform(subResource);
					return Stream.of(subResourceTreeVo);
				}
				return null;
			}
			if (ResourceTypeEnums.data.name().equals(typeCode) || ResourceTypeEnums.service.name().equals(typeCode) || ResourceTypeEnums.role.name().equals(typeCode)) {
				return null;
			}
			if (CollUtil.isNotEmpty(skip) && skip.contains(typeCode)) {
				return treeSubResources(subResource, skip, condition, id, onlyDomain).stream();
			} else {
				ResourceTreeVo subResourceTreeVo = transform(subResource);
				List<ResourceTreeVo> subChildren = treeSubResources(subResource, skip, condition, id, onlyDomain);
				if (CollUtil.isEmpty(subChildren) && !subResource.getName().contains(condition)) {
					return null;
				}
				subResourceTreeVo.setCount(subChildren.size());
				subResourceTreeVo.setChildren(subChildren);
				return Stream.of(subResourceTreeVo);
			}
		}).filter(Objects::nonNull).collect(Collectors.toList());
	}

	private ResourceTreeVo transform(Resource resource) {
		ResourceTreeVo subResourceTreeVo = new ResourceTreeVo();
		subResourceTreeVo.setId(resource.getId());
		subResourceTreeVo.setCode(resource.getCode());
		subResourceTreeVo.setName(resource.getName());
		subResourceTreeVo.setVersion(resource.getVersion());
		subResourceTreeVo.setType(BeanUtil.copyProperties(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
		Industry industry = resource.getIndustry();
		if (null == industry) {
			subResourceTreeVo.setIndustry(DEFAULT_INDUSTRY);
		} else {
			subResourceTreeVo.setIndustry(new Industry(industry.getId(), industry.getIndustryName(), industry.getParent()));
		}
		return subResourceTreeVo;
	}

	private int countSubResources(Resource resource, List<String> skip) {
		List<Reference> references = referenceRepository.findByParent(resource);
		int count = (int) references.stream().filter(reference -> {
			String code = reference.getResource().getResourceType().getCode();
			return CollUtil.isEmpty(skip) || !skip.contains(code);
		}).count();
		for (Reference reference : references) {
			count += countSubResources(reference.getResource(), skip);
		}
		return count;
	}



}
