package com.sunsheen.mom.base.source.service.impl;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.service.ProjectReferenceRecordService;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.common.utils.RecommendUtils;
import com.sunsheen.mom.common.exception.DasException;
import org.apache.commons.text.similarity.FuzzyScore;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceInfoVo;
import com.sunsheen.mom.base.source.repository.HotCountRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.collection.CollUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Administrator
 */
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl implements ResourceService {

	private final ResourceRepository resourceRepository;

	private final ReferenceRepository referenceRepository;

	private final HotCountRepository hotCountRepository;

	public final StorageStrategy storageStrategy;

	private final ApplicationContext applicationContext;

	public final IamService iamService;

	private final RecommendService recommendService;

	private final ProjectReferenceRecordService projectReferenceRecordService;

	private final BaseSourceProperties baseSourceProperties;
	private final ResourceComponentRepository resourceComponentRepository;

	@Override
	public Restful find(String id) {
		if (!resourceRepository.existsById(id)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("此资源不存在").build();
		}
		Resource resource = resourceRepository.findById(id).get();
		List<String> objectType = ResourceTypeEnums.findAllByPid(ResourceTypeEnums.object).stream().map(ResourceTypeEnums::name).toList();
		List<Reference> references = referenceRepository.findByResource_resourceType_codeInAndParent(objectType,
				resource);
		List<Reference> parent = referenceRepository.findByResource(resource);
		List<String> role = new ArrayList<>();
		List<String> data = new ArrayList<>();
		List<ObjectDataMetadata.Service> service = new ArrayList<>();
		for (Reference reference : references) {
			String code = reference.getResource().getCode();
			String typeCode = reference.getResource().getResourceType().getCode();
			if (ResourceTypeEnums.data.name().equals(typeCode)) {
				data.add(code);
			} else if (ResourceTypeEnums.service.name().equals(typeCode)) {
				ObjectDataMetadata.Service service1 = new ObjectDataMetadata.Service(code, null);
				service.add(service1);
			} else if (ResourceTypeEnums.role.name().equals(typeCode)) {
				role.add(code);
			}
		}
		// 处理用户
		IamAccountDto iamAccountDto = findUser(resource.getId());
		ObjectDataMetadata objectDataMetadata = new ObjectDataMetadata();
		objectDataMetadata.setService(service);
		objectDataMetadata.setData(data);
		objectDataMetadata.setRole(role);
		ResourceInfoVo resourceInfoVo = new ResourceInfoVo();
		resourceInfoVo.setResource(resource);
		resourceInfoVo.setParent(parent.stream().map(Reference::getParent).toList());
		resourceInfoVo.setCreator(iamAccountDto);
		resourceInfoVo.setObjectDataMetadata(objectDataMetadata);
		return Restful.builder().data(resourceInfoVo).msg("查询成功").build();
	}

	private IamAccountDto findUser(String userId) {
		IamAccountDto iamAccountDto = null;
		if (StrUtil.isNotEmpty(userId)) {
			if (BaseSourceConstants.DEFAULT_USER.equals(userId)) {
				iamAccountDto = new IamAccountDto();
				iamAccountDto.setAccount(BaseSourceConstants.DEFAULT_USER);
				iamAccountDto.setName(BaseSourceConstants.DEFAULT_USER);
			} else {
				iamAccountDto = iamService.getUserById(userId);
			}
		}
		return iamAccountDto;
	}

	@Override
	public Restful<?> find(ComponentLimitDto limitDto) {
		String type = limitDto.getBucket();
		Integer page = limitDto.getPage();
		Integer limit = limitDto.getLimit();
		String name = limitDto.getName();

		Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
			List<Predicate> list = new ArrayList<>();
			if (StrUtil.isNotEmpty(type)) {
				list.add(criteriaBuilder.equal(root.get("bucket"), type));
			}

			if (StrUtil.isNotEmpty(name)) {
				list.add(criteriaBuilder.like(root.get("name"), "%" + name + '%'));
			}
			// 转数组
			return criteriaBuilder.and(list.toArray(new Predicate[list.size()]));
		};
		String sortField = StrUtil.isNotEmpty(limitDto.getOrder()) ? limitDto.getOrder() : "updateTime";
		Sort sort = Sort.by(sortField).ascending();
		if (StrUtil.isNotEmpty(limitDto.getSort()) && "desc".equals(limitDto.getSort())) {
			sort = Sort.by(sortField).descending();
		}
		if (page != null && limit != null) {
			Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, sort);
			Page<Resource> res = resourceRepository.findAll(specification, pageable);
			return Restful.builder().data(res.getContent()).count(Integer.parseInt(res.getTotalElements() + ""))
					.build();
		}
		List<Resource> resources = resourceRepository.findAll(specification, sort);
		return Restful.builder().data(resources).count(resources.size()).build();
	}

	@Override
	public Restful<List<String>> getAllChildResourceTypeIds(String id, List<ResourceTypeEnums> needTypes) {
		List<String> result = new ArrayList<>();
		result.add(id);

		// 查询直接子节点
		Resource resource = new Resource();
		resource.setId(id);
		List<String> typeCodes = needTypes.stream().map(ResourceTypeEnums::name).toList();
		List<Reference> children = referenceRepository.findAllByParentAndResource_ResourceType_CodeIn(resource, typeCodes);
		for (Reference child : children) {
			// 递归获取子节点的后代
			result.addAll(getAllChildResourceTypeIds(child.getResource().getId(), needTypes).getData());
		}
		return Restful.okWithData(result);
	}

	@Override
	public Restful update(ResourceVo vo) {
		Optional<Resource> byId = resourceRepository.findById(vo.getId());
		if (byId.isEmpty()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();
		}
		Resource b = byId.get();
		if (StrUtil.isNotBlank(vo.getName())) {
			b.setName(vo.getName());
		}
		if (StrUtil.isNotBlank(vo.getDescription())) {
			b.setDescription(vo.getDescription());
		}
		resourceRepository.save(b);
		return Restful.ok("更新成功");
	}

	@Override
	public Restful<?> findVersion(String id) {
		Resource resource = resourceRepository.findById(id).orElseThrow(() -> new DasException("未找到该资源"));
		List<Resource> list = resourceRepository.findAllByCode(resource.getCode());
		return Restful.okWithData(list);
	}

	@Override
	public Restful<Resource> findLatestByCode(String code) {
		List<Resource> list = resourceRepository.findAllByCode(code);
		if (list.isEmpty()) {
			return Restful.okWithData(null);
		}
		list.sort((o1, o2) -> {
			Double v1 = Double.parseDouble(o1.getVersion());
			Double v2 = Double.parseDouble(o2.getVersion());
			if (v1.equals(v2)) {
				return 0;
			}
			return v1 - v2 > 0 ? -1 : 1;
		});
		return Restful.okWithData(list.getFirst());
	}

    @Override
    public Restful<Resource> findById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("资源不存在");
        }
        return Restful.okWithData(optional.get());
    }

    @Override
    public Restful<List<RecommendVo>> findLike(String name, String typeCode) {
        if (StrUtil.isBlank(name) || StrUtil.isBlank(typeCode)) {
            return Restful.okWithData(Collections.emptyList());
        }
        FuzzyScore fuzzyScore = new FuzzyScore(Locale.getDefault());

        Specification<Resource> specification = (root, cq, cb) ->{
            return cb.equal(root.get("resourceType").get("code"), typeCode);
        };
        long total = resourceRepository.count(specification);
        if (total == 0) {
            return Restful.okWithData(Collections.emptyList());
        }
        // 目标名长度，归一化分母
        double maxPossibleScore = RecommendUtils.calculateSimilarity(name, name, fuzzyScore);
        // 最小堆维护Top10
        PriorityQueue<RecommendVo> top10 = new PriorityQueue<>(Comparator.comparingDouble(RecommendVo::getScore));

        for (int offset = 0; offset < total; offset += 3000) {
            Pageable pageable = PageRequest.of(offset / 3000, 3000);
            Page<Resource> page = resourceRepository.findAll(specification, pageable);

            for (Resource item : page.getContent()) {
                if (StrUtil.isBlank(item.getName())) continue;
                double rawScore = RecommendUtils.calculateSimilarity(name, item.getName(), fuzzyScore);
                double score = rawScore / maxPossibleScore;
                score = Math.round(score * 100.0) / 100.0;
                RecommendVo vo = new RecommendVo(item, score);
                if (top10.size() < 15) {
                    top10.offer(vo);
                }else if (score >= 0.999) {
                    if (score > top10.peek().getScore()) {
                        top10.poll();
                    }
                    top10.offer(vo);
                }else if (score > top10.peek().getScore()) {
                    top10.poll();
                    top10.offer(vo);
                }
            }
        }

        List<RecommendVo> result = new ArrayList<>(top10);
        result.sort(Comparator.comparingDouble(RecommendVo::getScore).reversed());
        // 找这10个资源的父级
        List<Reference> references = referenceRepository.findByResourceIn(result.stream().map(RecommendVo::getResource).collect(Collectors.toSet()));
        List<Resource> list = references.stream().map(Reference::getParent).filter(Objects::nonNull).toList();
        List<Reference> unitRef = referenceRepository.findByResourceIn(new HashSet<>(list));
        for (RecommendVo vo : result) {
             references.stream().filter(item -> item.getResource().getId().equals(vo.getResource().getId()))
                    .findFirst().ifPresent(reference ->{
                        if (Objects.isNull(reference.getParent())) {
                            return;
                        }
                        // 有父级的就名称拼上父级名称
                         Resource resource = vo.getResource();
                         String resourceName = resource.getName() + "(" + reference.getParent().getName() + ")";
                         // 如果是页面逻辑流则需要把场景单元带上
                         if (BucketEnums.PAGE_FLOW_COMPONENT_BUCKET.getValue().equals(resource.getBucket())) {
                             Optional<Reference> first = unitRef.stream().filter(item -> Objects.nonNull(item.getParent())
                                     && item.getResource().getId().equals(reference.getParent().getId())).findFirst();
                             if (first.isPresent()) {
                                 Reference unit = first.get();
                                 resourceName = resource.getName() + "(" + unit.getParent().getName() + "-" + reference.getParent().getName() + ")";
                             }
                         }
                         resource.setName(resourceName);
                     });
        }

        return Restful.okWithData(result);
    }

    @Override
    public Restful<?> getMeta(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("资源不存在");
        }
        Resource resource = optional.get();
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        if (!file.exists()) {
            return Restful.error("文件不存在");
        }
        return Restful.okWithData(FileUtil.readJsonToMap(file));
    }

	@Override
	public Restful<DownloadVo> zipHpkByType(String type) {
		List<Resource> list = resourceRepository.findAllByResourceType_code(type);
		DownloadVo vo = new DownloadVo();
		vo.setFileName(type+".zip");
		File file = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr()).toFile();
		file.mkdir();
		for (Resource resource : list) {
			String bucket = resource.getBucket();
			if (StrUtil.isEmpty(bucket) || !applicationContext.containsBean("download" + bucket)) {
				return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("打包成功")
						.msg("[" + resource.getName() + "]此数据不支持下载").build();
			}
			DownloadStrategy downloadStrategy = applicationContext.getBean("download" + bucket, DownloadStrategy.class);
			DownloadVo downloadVo = downloadStrategy.download(resource.getId());
			addHotCount(resource);
			ZipUtil.unzip(downloadVo.getFile(), Paths.get(file.getAbsolutePath(), resource.getId()).toFile());
		}
		vo.setFile(ZipUtil.zip(file));
		FileUtil.del(file);
		return Restful.okWithData(vo);
	}


	@Override
	public Restful findChildren(String id, List<String> skip) {
		if (!resourceRepository.existsById(id)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("此资源不存在").build();
		}
		Resource resource = resourceRepository.findById(id).get();

		List<ResourceInfoVo> sub = treeSubResources(resource, skip);
		ResourceInfoVo resourceInfoVo = new ResourceInfoVo();
		resourceInfoVo.setResource(resource);
		resourceInfoVo.setChildren(sub);
		return Restful.builder().data(sub).build();
	}

	@Override
	public Restful<DownloadVo> zipHpk(String id) {
		Resource resource = resourceRepository.findById(id).get();
		String bucket = resource.getBucket();
		if (StrUtil.isEmpty(bucket) || !applicationContext.containsBean("download" + bucket)) {
			return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("打包成功")
					.msg("[" + resource.getName() + "]此数据不支持下载").build();
		}
		DownloadStrategy downloadStrategy = applicationContext.getBean("download" + bucket, DownloadStrategy.class);
		DownloadVo downloadVo = downloadStrategy.download(id);
		addHotCount(resource);
		return Restful.<DownloadVo>builder().msg("打包成功").data(downloadVo).build();
	}

	private void addHotCount(Resource resource) {
		HotCount hotCount = hotCountRepository.findByName(resource.getName());
		if (null == hotCount) {
			hotCount = new HotCount();
			hotCount.setId(StrUtil.getPrimaryKey());
			hotCount.setType(resource.getBucket());
			hotCount.setCreator(resource.getCreator());
			hotCount.setName(resource.getName());
			hotCount.setCount(1);
		} else {
			hotCount.setCount(hotCount.getCount() + 1);
		}
		hotCountRepository.save(hotCount);
	}

	@Override
	@Transactional
	public Restful delete(String id) {
		Resource resource = resourceRepository.findById(id).get();
		List<Reference> references = findChildrenByDeletable(List.of(resource));
		List<Reference> delRef = referenceRepository.findByResource(resource);
		references.addAll(delRef);
		// 删除关联关系
		referenceRepository.deleteAll(references);
		List<Resource> delResources = new ArrayList<>();
		for (Reference reference : references) {
			Resource res = reference.getResource();
			boolean deletable = referenceRepository.existsByResource(res);
			if (!deletable) {
				delResources.add(res);
			}
		}
		delResources.add(resource);
		// 如果是业务构件需要删除管理的三种构件资源
		if (ResourceTypeEnums.businessComponent.name().equals(resource.getResourceType().getCode())) {
			resourceComponentRepository.deleteAllByResourceId(resource.getId());
		}
		resourceRepository.deleteAll(delResources);
		List<String> ids = delResources.stream().map(Resource::getId).toList();
		// 删除构件溯源
		projectReferenceRecordService.deleteByResourceIds(ids);
		// 删除关键字
		recommendService.deleteByResourceIds(ids);
		// 删除资源
		for (Resource del : delResources) {
			storageStrategy.removeFile(del.getBucket(), del.getCode(), del.getVersion(), del.getFileName());
		}

		return Restful.builder().msg("删除成功").build();
	}

	@Override
	public Restful<?> enable(String id, String enable) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.builder().msg("没有该资源！").build();
		}
		Resource resource = optional.get();
		if ("Y".equals(enable) || "N".equals(enable)) {
			resource.setEnabled(enable);
		} else {
			return Restful.builder().msg("标识不合法！").build();
		}
		resourceRepository.save(resource);
		return Restful.ok("Y".equals(enable)?"启用成功":"禁用成功");
	}

	/**
	 * @param resources
	 * @return
	 */
	private List<Reference> findChildrenByDeletable(List<Resource> resources) {
		List<Reference> result = new ArrayList<>();
		if (CollUtil.isEmpty(resources)) {
			return result;
		}
		List<Reference> references = referenceRepository.findByParentIn(resources);
		result.addAll(references);
		result.addAll(findChildrenByDeletable(references.stream()
				.filter(item -> {
					if (Objects.isNull(item.getResource()) || Objects.isNull(item.getParent())) {
						return true;
					}
					return !item.getResource().getId().equals(item.getParent().getId());
				})
				.map(Reference::getResource).toList()));
		return result;
	}

	private List<ResourceInfoVo> treeSubResources(Resource resource, List<String> skip) {
		List<String> role = new ArrayList<>();
		List<String> data = new ArrayList<>();
		List<ObjectDataMetadata.Service> service = new ArrayList<>();
		List<Reference> references = referenceRepository.findByParent(resource);
		return references.stream().flatMap(reference -> {
			Resource subResource = reference.getResource();
			String code = subResource.getCode();
			String typeCode = subResource.getResourceType().getCode();
			if (ResourceTypeEnums.data.name().equals(typeCode)) {
				data.add(code);
				return null;
			} else if (ResourceTypeEnums.service.name().equals(typeCode)) {
				ObjectDataMetadata.Service service1 = new ObjectDataMetadata.Service(code, null);
				service.add(service1);
				return null;
			} else if (ResourceTypeEnums.role.name().equals(typeCode)) {
				role.add(code);
				return null;
			} else {
				if (CollUtil.isNotEmpty(skip) && skip.contains(typeCode)) {
					return treeSubResources(subResource, skip).stream();
				} else {
					ResourceInfoVo resourceInfoVo = new ResourceInfoVo();
					resourceInfoVo.setResource(subResource);
					List<ResourceInfoVo> subChildren = treeSubResources(subResource, skip);
					resourceInfoVo.setChildren(subChildren);
					ObjectDataMetadata objectDataMetadata = new ObjectDataMetadata();
					objectDataMetadata.setService(service);
					objectDataMetadata.setData(data);
					objectDataMetadata.setRole(role);
					resourceInfoVo.setObjectDataMetadata(objectDataMetadata);
					return Stream.of(resourceInfoVo);
				}
			}
		}).filter(Objects::nonNull).collect(Collectors.toList());
	}

	

}
