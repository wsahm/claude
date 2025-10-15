package com.sunsheen.mom.base.source.service.impl;

import static com.sunsheen.mom.base.source.service.impl.SceneServiceImpl.getObjectDataMetadata;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import org.apache.commons.io.FileUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import cn.hutool.core.bean.BeanUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SceneUnitServiceImpl implements SceneUnitService {

	private final ResourceRepository resourceRepository;

	private final ReferenceRepository referenceRepository;

	private final StorageStrategy storageStrategy;

	private final IamService iamService;

    private final RecommendService recommendService;

	@Override
	public Restful findAll(ResourceLimitDto resourceLimitDto) {
		int page = resourceLimitDto.getPage();
		int limit = resourceLimitDto.getLimit();
		String name = resourceLimitDto.getName();
		String code = resourceLimitDto.getCode();
		String type = resourceLimitDto.getType();
        String industryId = resourceLimitDto.getIndustryId();
        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
			// 查询条件的集合
			List<Predicate> list = new ArrayList<>();
			if (StrUtil.isNotEmpty(name)) {
				list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
			}
			if (StrUtil.isNotEmpty(code)) {
				list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
			}
            // 行业
            if (StrUtil.isNotEmpty(industryId)) {
                boolean b = BaseSourceConstants.DEFAULT_INDUSTRY.stream().anyMatch(industry -> Objects.equals(industry.getId(), industryId));
                Predicate predicate = criteriaBuilder.equal(root.get("industry").get("id"), industryId);
                // 如果是标准行业则需要查询行业为null的资源
                if (b) {
                    predicate = criteriaBuilder.or(criteriaBuilder.isNull(root.get("industry")), predicate);
                }
                list.add(predicate);
            }
			list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.sceneUnit.name()));
			// 转数组
			return criteriaBuilder.and(list.toArray(new Predicate[0]));
		};
		Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
		Page<Resource> resources = resourceRepository.findAll(specification, pageable);
		// 统计子数据
		List<Reference> list = referenceRepository.findByParentIn(resources.getContent());
        List<Resource> pageList = list.stream().filter(item -> item.getResource().getResourceType().getCode().equals(ResourceTypeEnums.page.name())).map(Reference::getResource).toList();
		Map<String, List<Reference>> groupMap = list.stream().collect(Collectors.groupingBy((item) -> item.getParent().getId()));
		// 查询页面逻辑流
		Map<String, List<Reference>> pageFlowGroup = referenceRepository.findByParentIn(pageList).stream().collect(Collectors.groupingBy((item) -> item.getParent().getId()));
		List<SceneUnitDetailsVo> result = new ArrayList<>();
		for (Resource resource : resources.getContent()) {
			SceneUnitDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(resource, SceneUnitDetailsVo.class);
			List<Reference> references = groupMap.get(resource.getId());
			result.add(sceneUnitDetailsVo);
			if (Objects.isNull(references)) {
				continue;
			}
            List<Resource> serviceList = references.stream().filter(reference -> reference.getResource().getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())).map(Reference::getResource).toList();
            sceneUnitDetailsVo.setServiceAssemblies(serviceList);
            List<Resource> unitPageList = references.stream().filter(reference -> reference.getResource().getResourceType().getCode().equals(ResourceTypeEnums.page.name())).map(Reference::getResource).toList();
			sceneUnitDetailsVo.setPages(unitPageList);
			List<Resource> unitPageFlowList = new ArrayList<>();
			for (Resource unitPage : unitPageList) {
				List<Reference> pageFlowReference = pageFlowGroup.get(unitPage.getId());
				if (Objects.isNull(pageFlowReference)) {
					continue;
				}
				unitPageFlowList.addAll(pageFlowReference.stream().map(Reference::getResource).toList());
			}
			sceneUnitDetailsVo.setPageFlows(unitPageFlowList);
		}
		return Restful.builder().count((int) resources.getTotalElements()).data(result).build();
	}

	@Override
	public Restful<SceneUnitDetailsVo> findById(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.<SceneUnitDetailsVo>builder().msg("没有该场景单元！").build();
		}
		
		Resource resource = optional.get();
		SceneUnitDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(resource, SceneUnitDetailsVo.class);
        List<Reference> childList = referenceRepository.findByParent(resource);
        sceneUnitDetailsVo.setPages(childList.stream().map(Reference::getResource).filter(r -> ResourceTypeEnums.page.name().equals(r.getBucket())).toList());
        sceneUnitDetailsVo.setServiceAssemblies(childList.stream().map(Reference::getResource).filter(r -> ResourceTypeEnums.assemble.name().equals(r.getResourceType().getCode())).toList());
		List<Reference> list = referenceRepository.findByParentIn(sceneUnitDetailsVo.getPages());
		sceneUnitDetailsVo.setPageFlows(list.stream().map(Reference::getResource).filter(r -> BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(r.getBucket())).toList());
		sceneUnitDetailsVo.setObjectData(getObjectDataMetadata(referenceRepository.findByResource_resourceType_codeInAndParent(
				ResourceTypeEnums.findAllByPid(ResourceTypeEnums.object).stream().map(ResourceTypeEnums::name).toList(), resource)));
		if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
			sceneUnitDetailsVo.setUploader(BaseSourceConstants.DEFAULT_USER);
		} else {
			IamAccountDto dto = iamService.getUserById(resource.getCreator());
			if (Objects.nonNull(dto)) {
				sceneUnitDetailsVo.setUploader(dto.getName());
			}
		}

		// 从文件中获取
		File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
		try {
			String str = FileUtils.readFileToString(file, "UTF-8");
			sceneUnitDetailsVo.setMainBizObject(JSON.parseObject(str, SceneUnitMetadata.class).getSource().getMainBizObject());
		} catch (IOException e) {
			log.error(e.getMessage(), e);
			throw new RuntimeException(e);
		}

		return Restful.<SceneUnitDetailsVo>builder().data(sceneUnitDetailsVo).msg("获取成功！").build();
	}

	@Override
	public Restful<?> editSceneUnit(String id, String name, String description) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.builder().msg("没有该场景单元！").build();
		}
		Resource resource = optional.get();
		resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
		resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
		resourceRepository.save(resource);

		File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
		try {
			String str = FileUtils.readFileToString(file, "UTF-8");
			SceneUnitMetadata sceneMetadata = JSON.parseObject(str, SceneUnitMetadata.class);
			BaseMetadata.Meta meta = sceneMetadata.getMeta();
			meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
			meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
			if (file.exists()) {
				file.delete();
			}
			// 创建文件
			file.createNewFile();
			// 写入文件 不要使用try with resource，先拿write会导致文件先被清空，进而空指针报错
			Writer write = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
			write.write(JSON.toJSONString(sceneMetadata));
			write.flush();
		} catch (IOException e) {
			log.error(e.getMessage(), e);
			throw new RuntimeException(e);
		}
		return Restful.builder().msg("修改成功！").build();
	}

	@Override
	public Restful<List<SceneMetadata>> findAllDetails() {
		List<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.sceneUnit.name());
		List<SceneMetadata> result = new ArrayList<>(resources.size());
		try {
			for (Resource resource : resources) {
				File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
				String str = FileUtils.readFileToString(file, "UTF-8");
				SceneMetadata sceneMetadata = JSON.parseObject(str, SceneMetadata.class);
				result.add(sceneMetadata);
			}
		} catch (IOException e) {
			log.info(e.getMessage(), e);
		}
		return Restful.<List<SceneMetadata>>builder().data(result).msg("获取成功！").build();
	}

	@Override
	public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
		int page = Math.max(resourceLimitDto.getPage() - 1, 0);
		int limit = resourceLimitDto.getLimit();
		String id = resourceLimitDto.getId();
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.builder().msg("没有该场景单元！").build();
		}
		Resource resource = optional.get();

		List<Resource> subDomain;
		if ((ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode()))) {
			return Restful.builder().count(1).data(List.of(resource)).build();
		} else if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
			subDomain = referenceRepository.findByParent(resource).stream().map(Reference::getResource).collect(Collectors.toList());
			subDomain.add(resource);
		} else if (ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())) {
			subDomain = List.of(resource);
		} else {
			return Restful.builder().msg("没有该场景单元！").build();
		}
		List<Resource> resources = getResourceByParent(subDomain, resourceLimitDto.getIndustryId());
		int count = resources.size();
		resources = resources.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
		return Restful.builder().count(count).data(resources).build();
	}

	@Override
	public Restful findAll() {
		List<Resource> resources = resourceRepository
				.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.sceneUnit.name());
		return Restful.builder().data(resources).count(resources.size()).build();
	}

	@Override
	public Restful<?> tree(TreeQueryParams params) {
		ComponentTreeVo componentTreeVo = new ComponentTreeVo();
		componentTreeVo.setId("-1");
		componentTreeVo.setName("全部构件");
		componentTreeVo.setIsLeaf(false);
		componentTreeVo.setParentId(null);
		List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository,
                ResourceTypeEnums.sceneUnit, params);
		componentTreeVo.setChildren(domainTree);
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());

		return Restful.okWithData(componentTreeVo);
	}

    @Override
    public Restful<List<ComponentTreeVo>> recommend(String keyword) {
        // 推荐出场景单元
        List<RecommendVo> list = recommendService.find(ResourceTypeEnums.sceneUnit.name(), keyword);
        // 找到这些场景单元的子元素
        List<ComponentTreeVo> result = new ArrayList<>();
        for (RecommendVo recommendVo : list) {
            ComponentTreeVo componentTreeVo = new ComponentTreeVo();
            Resource resource = recommendVo.getResource();
            componentTreeVo.setId(resource.getId());
            componentTreeVo.setName(resource.getName());
            componentTreeVo.setVersion(resource.getVersion());
            List<ComponentTreeVo> children = getUnitChildren(resource);
            componentTreeVo.setChildren(children);
            componentTreeVo.setResourceType(BeanUtil.toBean(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
            result.add(componentTreeVo);
        }
        return Restful.okWithData(result);
    }

    private List<ComponentTreeVo> getUnitChildren(Resource resource) {
        List<Reference> list = referenceRepository.findByParent(resource);
        List<ComponentTreeVo> result = new ArrayList<>();
        if (list.isEmpty()) {
            return result;
        }
        for (Reference reference : list) {
            ComponentTreeVo componentTreeVo = new ComponentTreeVo();
            Resource ref = reference.getResource();
            if (!ResourceTypeEnums.page.name().equals(ref.getResourceType().getCode())
                    && !ResourceTypeEnums.pageFlowComponent.name().equals(ref.getBucket())) {
                continue;
            }
            componentTreeVo.setId(ref.getId());
            componentTreeVo.setName(ref.getName());
            componentTreeVo.setVersion(ref.getVersion());
            List<ComponentTreeVo> children = getUnitChildren(ref);
            componentTreeVo.setChildren(children);
            componentTreeVo.setResourceType(BeanUtil.toBean(resource.getResourceType(), ResourceTreeVo.ResourceType.class));
            componentTreeVo.setParentId(resource.getId());
            result.add(componentTreeVo);
        }
        return result;
    }

    private List<Resource> getResourceByParent(List<Resource> subDomain, String type) {
		List<Resource> result = new ArrayList<>();
		for (Resource r : subDomain) {
			if (!r.getResourceType().getCode().equals(ResourceTypeEnums.domain.name())
					&& !r.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
				continue;
			}
            Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
                // 查询条件的集合
                List<Predicate> list = new ArrayList<>();
                // 行业
                if (StrUtil.isNotEmpty(type)) {
                    boolean b = BaseSourceConstants.DEFAULT_INDUSTRY.stream().anyMatch(industry -> Objects.equals(industry.getId(), type));
                    Predicate predicate = criteriaBuilder.equal(root.get("industry").get("id"), type);
                    // 如果是标准行业则需要查询行业为null的资源
                    if (b) {
                        predicate = criteriaBuilder.or(criteriaBuilder.isNull(root.get("industry")), predicate);
                    }
                    list.add(predicate);
                }
                Predicate predicate = criteriaBuilder.equal(root.get("domainCode"), r.getCode());
                if (BaseSourceConstants.OTHER_DOMAIN_CODE.equals(r.getCode())) {
                    predicate = criteriaBuilder.or(criteriaBuilder.isNull(root.get("domainCode")), predicate);
                }
                list.add(predicate);
                list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.sceneUnit.name()));
                // 转数组
                return criteriaBuilder.and(list.toArray(new Predicate[0]));
            };
            result.addAll(resourceRepository.findAll(specification));
		}
		return result;
	}

}
