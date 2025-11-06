package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.*;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.*;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.RecommendService;
import com.sunsheen.mom.base.source.service.ReconTemplateService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.*;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static com.sunsheen.mom.base.source.service.impl.SceneServiceImpl.getObjectDataMetadata;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconTemplateServiceImpl implements ReconTemplateService {

	private final ResourceRepository resourceRepository;

	private final ReferenceRepository referenceRepository;

	private final StorageStrategy storageStrategy;

	private final IamService iamService;

    private final RecommendService recommendService;

    private final BaseSourceProperties baseSourceProperties;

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
			list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.reconstitutionTemplate.name()));
			// 转数组
			return criteriaBuilder.and(list.toArray(new Predicate[0]));
		};
		Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
		Page<Resource> resources = resourceRepository.findAll(specification, pageable);
		// 统计子数据
		List<Reference> list = referenceRepository.findByParentIn(resources.getContent());
        // 按照场景单元给资源分组
		Map<String, List<Reference>> groupMap = list.stream().collect(Collectors.groupingBy((item) -> item.getParent().getId()));
		List<ReconTemplateDetailsVo> result = new ArrayList<>();
        for (Resource resource : resources.getContent()) {
            ReconTemplateDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(resource, ReconTemplateDetailsVo.class);
			List<Reference> references = groupMap.get(resource.getId());
			result.add(sceneUnitDetailsVo);
			if (Objects.isNull(references)) {
				continue;
			}
            // 外部服务构件数量
            long count = references.stream().filter(reference -> reference.getResource().getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())).count();
            sceneUnitDetailsVo.setServiceCompCount(count);
            ReconTemplateCommonCompVo data = getCommonComponent(resource.getId()).getData();
            sceneUnitDetailsVo.setGeneralCompCount(data.getComponentCount());
		}
		return Restful.builder().count((int) resources.getTotalElements()).data(result).build();
	}

	@Override
	public Restful<SceneUnitDetailsVo> findById(String id) {
		Optional<Resource> optional = resourceRepository.findById(id);
		if (optional.isEmpty()) {
			return Restful.<SceneUnitDetailsVo>builder().msg("没有该重构候选模板！").build();
		}
		
		Resource resource = optional.get();
		SceneUnitDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(resource, SceneUnitDetailsVo.class);
		sceneUnitDetailsVo.setPages(referenceRepository.findByParent(resource).stream().map(Reference::getResource).filter(r -> ResourceTypeEnums.page.name().equals(r.getBucket())).toList());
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
			return Restful.builder().msg("没有该重构候选模板！").build();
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
		List<Resource> resources = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.reconstitutionTemplate.name());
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
			return Restful.builder().msg("没有该重构候选模板！").build();
		}
		Resource resource = optional.get();

		List<Resource> subDomain;
		if ((ResourceTypeEnums.reconstitutionTemplate.name().equals(resource.getResourceType().getCode()))) {
			return Restful.builder().count(1).data(List.of(resource)).build();
		} else if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
			subDomain = referenceRepository.findByParent(resource).stream().map(Reference::getResource).collect(Collectors.toList());
			subDomain.add(resource);
		} else if (ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())) {
			subDomain = List.of(resource);
		} else {
			return Restful.builder().msg("没有该重构候选模板！").build();
		}
		List<Resource> resources = getResourceByParent(subDomain, resourceLimitDto.getIndustryId());
		int count = resources.size();
		resources = resources.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        // 统计子数据
        List<Reference> list = referenceRepository.findByParentIn(resources);
        // 按照场景单元给资源分组
        Map<String, List<Reference>> groupMap = list.stream().collect(Collectors.groupingBy((item) -> item.getParent().getId()));
        List<ReconTemplateDetailsVo> result = new ArrayList<>();
        for (Resource item : resources) {
            ReconTemplateDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(item, ReconTemplateDetailsVo.class);
            List<Reference> references = groupMap.get(item.getId());
            result.add(sceneUnitDetailsVo);
            if (Objects.isNull(references)) {
                continue;
            }
            // 外部服务构件数量
            long assembleCount = references.stream().filter(reference -> reference.getResource().getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())).count();
            sceneUnitDetailsVo.setServiceCompCount(assembleCount);
            ReconTemplateCommonCompVo data = getCommonComponent(item.getId()).getData();
            sceneUnitDetailsVo.setGeneralCompCount(data.getComponentCount());
        }
		return Restful.builder().count(result.size()).data(result).build();
	}

	@Override
	public Restful findAll() {
		List<Resource> resources = resourceRepository
				.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.reconstitutionTemplate.name());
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
                ResourceTypeEnums.reconstitutionTemplate, params);
		componentTreeVo.setChildren(domainTree);
		componentTreeVo.setNum(componentTreeVo.getChildren().size());
		componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());

		return Restful.okWithData(componentTreeVo);
	}

    @Override
    public Restful<?> getExternalServiceComponent(String id) {
        List<Reference> references = referenceRepository.findByParentIdAndTypeCode(id, ResourceTypeEnums.assemble.name());
        return Restful.okWithData(references.stream().map(Reference::getResource).toList());
    }

    @Override
    public Restful<ReconTemplateCommonCompVo> getCommonComponent(String id) {
        ReconTemplateCommonCompVo componentTreeVo = new ReconTemplateCommonCompVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setChildren(new ArrayList<>());
        // 获取页面中的基础页面构件
        List<Resource> pageList = referenceRepository.findByParentIdAndTypeCode(id, ResourceTypeEnums.page.name()).stream().map(Reference::getResource).toList();
        componentTreeVo.getChildren().add(handlerPageCommonComponent(pageList));
        // 获取页面下页面逻辑流中的节点
        componentTreeVo.getChildren().add(handlerPageFlowCommonComponent(pageList));
        // 获取服务装配中的节点
        componentTreeVo.getChildren().add(handlerAssembleCommonComponent(id));
        // 统计数量
        componentTreeVo.setNum((long) componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToLong(ReconTemplateCommonCompVo::getComponentCount).sum());

        return Restful.okWithData(componentTreeVo);
    }

    @Override
    public File export() {
        File file = Paths.get(baseSourceProperties.getTmpPath(), StrUtil.getPrimaryKey(), "重构候选模板.xlsx").toFile();
        ExcelWriter writer = ExcelUtil.getWriter(file);
        writer.writeHeadRow(Arrays.asList("编码", "名称", "版本", "构件分类", "数量", "构件名称"));
        // 拿到全部重构候选模板
        List<Resource> list = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.reconstitutionTemplate.name());
        int index = 1;
        for (Resource resource : list) {
            int unitStart = index;
            // 获取其下的通用构件
            ReconTemplateCommonCompVo data = getCommonComponent(resource.getId()).getData();
            int compStart = index;
            for (ReconTemplateCommonCompVo comp : data.getChildren()) {
                for (ReconTemplateCommonCompVo child : comp.getChildren()) {
                    writer.writeRow(List.of(resource.getCode(), resource.getName(), resource.getVersion(), "通用构件", "1", StrUtil.isBlank(child.getName())?child.getCode():child.getName()));
                    index++;
                }
            }
            // 合并通用构件
            if (compStart == index) {
                writer.writeRow(List.of(resource.getCode(), resource.getName(), resource.getVersion(), "通用构件", "0", ""));
                index++;
            }
            if (index - compStart > 1) {
                writer.merge(compStart, index - 1, 3, 3, "通用构件", null);
                writer.merge(compStart, index - 1, 4, 4, (index - compStart) + "", null);
            }
            // 写入专业构件
            writer.writeRow(List.of(resource.getCode(), resource.getName(), resource.getVersion(), "专业构件", "1", resource.getName()));
            index++;
            // 获取其下的外部服务构件
            int serviceStart = index;
            List<Reference> references = referenceRepository.findByParentIdAndTypeCode(resource.getId(), ResourceTypeEnums.assemble.name());
            for (Reference reference : references) {
                writer.writeRow(List.of(resource.getCode(), resource.getName(), resource.getVersion(), "外部服务构件", "1", reference.getResource().getName()));
                index++;
            }
            // 合并外部服务构件
            if (serviceStart == index) {
                writer.writeRow(List.of(resource.getCode(), resource.getName(), resource.getVersion(), "外部服务构件", "0", ""));
                index++;
            }
            if (index - serviceStart > 1) {
                writer.merge(serviceStart, index - 1, 3, 3, "外部服务构件", null);
                writer.merge(serviceStart, index - 1, 4, 4, (index - serviceStart) + "", null);
            }
            // 合并模板的名称
            writer.merge(unitStart, index - 1, 0, 0, resource.getCode(), null);
            writer.merge(unitStart, index - 1, 1, 1, resource.getName(), null);
            writer.merge(unitStart, index - 1, 2, 2, resource.getVersion(), null);
        }
        writer.flush();
        writer.autoSizeColumnAll();
        writer.close();
        return file;
    }

    /**
     * 获取页面下页面逻辑流中的节点
     * @param pageList
     * @return
     */
    private ReconTemplateCommonCompVo handlerPageFlowCommonComponent(List<Resource> pageList) {
        // 找到这些页面下的逻辑流
        List<Reference> list = referenceRepository.findByParentIn(pageList);
        ReconTemplateCommonCompVo commonCompVo = new ReconTemplateCommonCompVo();
        commonCompVo.setId(ResourceTypeEnums.pageFlowComponent.name());
        commonCompVo.setName("页面逻辑流构件");
        commonCompVo.setCode(ResourceTypeEnums.pageFlowComponent.name());
        Map<String, ReconTemplateCommonCompVo> childrenMap = new HashMap<>();
        // 处理逻辑流
        for (Reference reference : list) {
            Resource resource = reference.getResource();
            // 获取页面逻辑流元数据
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            if (!file.exists()) {
                log.error("页面逻辑流[{}]对应的元数据文件不存在", resource.getId());
                continue;
            }
            PageFlowMetadata metadata = FileUtil.readJsonToBean(file, PageFlowMetadata.class);
            // 没有节点直接退出
            if (Objects.isNull(metadata.getSource()) || Objects.isNull(metadata.getSource().getNodes())) {
                continue;
            }
            for (PageFlowMetadata.Node node : metadata.getSource().getNodes()) {
                ReconTemplateCommonCompVo vo = new ReconTemplateCommonCompVo();
                vo.setId(node.getId());
                PageFlowCommonCompEnums compEnums = PageFlowCommonCompEnums.getByCode(node.getType());
                if (Objects.nonNull(compEnums)) {
                    vo.setCode(compEnums.getCode());
                    vo.setName(compEnums.getName());
                    childrenMap.put(vo.getCode(), vo);
                    continue;
                }
                Map<String, Object> data = node.getData();
                vo.setCode(data.getOrDefault("name", "").toString());
                vo.setName(data.getOrDefault("zhName", "").toString());
                childrenMap.put(vo.getCode(), vo);
            }
        }
        // 设置子元素
        commonCompVo.setChildren(new ArrayList<>(childrenMap.values()));
        commonCompVo.setNum((long) commonCompVo.getChildren().size());
        commonCompVo.setComponentCount((long) commonCompVo.getChildren().size());
        return commonCompVo;
    }

    /**
     * 获取页面中的基础页面构件
     * @param pageList
     * @return
     */
    private ReconTemplateCommonCompVo handlerPageCommonComponent(List<Resource> pageList) {
        ReconTemplateCommonCompVo commonCompVo = new ReconTemplateCommonCompVo();
        commonCompVo.setId(ResourceTypeEnums.page.name());
        commonCompVo.setName("页面基础构件");
        commonCompVo.setCode(ResourceTypeEnums.page.name());
        Map<String, ReconTemplateCommonCompVo> childrenMap = new HashMap<>();
        // 处理逻辑流
        for (Resource resource : pageList) {
            // 获取页面逻辑流元数据
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            if (!file.exists()) {
                log.error("页面[{}]对应的元数据文件不存在", resource.getId());
                continue;
            }
            PageMetadata metadata = FileUtil.readJsonToBean(file, PageMetadata.class);
            // 没有节点直接退出
            if (Objects.isNull(metadata.getSource()) || Objects.isNull(metadata.getSource().getTypes())) {
                continue;
            }
            for (PageMetadata.Type type : metadata.getSource().getTypes()) {
                ReconTemplateCommonCompVo vo = new ReconTemplateCommonCompVo();
                vo.setId(type.getType());
                vo.setCode(type.getType());
                PageCommonCompEnums compEnums = PageCommonCompEnums.getByCode(type.getType());
                if (Objects.nonNull(compEnums)) {
                    vo.setName(compEnums.getName());
                }
                childrenMap.put(vo.getCode(), vo);
            }
        }
        // 设置子元素
        commonCompVo.setChildren(new ArrayList<>(childrenMap.values()));
        commonCompVo.setNum((long) commonCompVo.getChildren().size());
        commonCompVo.setComponentCount((long) commonCompVo.getChildren().size());
        return commonCompVo;
    }

    /**
     * 获取场景单元下的服务装配中的节点
     * @param id
     * @return
     */
    private ReconTemplateCommonCompVo handlerAssembleCommonComponent(String id) {
        List<Reference> list = referenceRepository.findByParentIdAndTypeCode(id, ResourceTypeEnums.assemble.name());
        ReconTemplateCommonCompVo commonCompVo = new ReconTemplateCommonCompVo();
        commonCompVo.setId(ResourceTypeEnums.assemble.name());
        commonCompVo.setName("服务装配构件");
        commonCompVo.setCode(ResourceTypeEnums.assemble.name());
        Map<String, ReconTemplateCommonCompVo> childrenMap = new HashMap<>();
        for (Reference reference : list) {
            Resource resource = reference.getResource();
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            if (!file.exists()) {
                log.error("服务装配[{}]对应的元数据文件不存在", resource.getId());
                continue;
            }
            ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
            // 解析其中的节点
            if (Objects.isNull(metadata.getSource())
                    || Objects.isNull(metadata.getSource().getFlow())
                    || Objects.isNull(metadata.getSource().getFlow().getNodes())) {
                continue;
            }
            for (ServiceAssembleMetadata.Node node : metadata.getSource().getFlow().getNodes()) {
                ReconTemplateCommonCompVo vo = new ReconTemplateCommonCompVo();
                vo.setId(node.getId());
                AssembleCommonCompEnums compEnums = AssembleCommonCompEnums.getByCode(node.getType());
                if (Objects.nonNull(compEnums)) {
                    vo.setCode(compEnums.getCode());
                    vo.setName(compEnums.getName());
                    childrenMap.put(vo.getCode(), vo);
                    continue;
                }
                Object component = node.getData().get("Component");
                if (Objects.isNull(component) || !(component instanceof Map map) ) {
                    continue;
                }
                vo.setCode(map.getOrDefault("name", "").toString());
                vo.setName(map.getOrDefault("memo", "").toString());
                childrenMap.put(vo.getCode(), vo);
            }
        }
        // 设置子元素
        commonCompVo.setChildren(new ArrayList<>(childrenMap.values()));
        commonCompVo.setNum((long) commonCompVo.getChildren().size());
        commonCompVo.setComponentCount((long) commonCompVo.getChildren().size());
        return commonCompVo;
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
                list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.reconstitutionTemplate.name()));
                // 转数组
                return criteriaBuilder.and(list.toArray(new Predicate[0]));
            };
            result.addAll(resourceRepository.findAll(specification));
		}
		return result;
	}

}
