package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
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
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DomainServiceImpl implements DomainService {

    private final ResourceRepository resourceRepository;

    private final ResourceTypeRepository resourceTypeRepository;

    private final ReferenceRepository referenceRepository;

    public final StorageStrategy storageStrategy;

    private final IndustryRepository industryRepository;

    private final Industry DEFAULT_INDUSTRY = new Industry("1", "标准化-ISO");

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
    public Restful tree(List<String> skip, String condition) {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWith(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW);
        List<ResourceTreeVo> resourceTreeVos = resources.stream().map(resource -> {
            List<ResourceTreeVo> sub = treeSubResources(resource, skip, condition, null);
            ResourceTreeVo resourceTreeVo = transform(resource);
            resourceTreeVo.setCount(sub.size());
            resourceTreeVo.setChildren(sub);
            return resourceTreeVo;
        }).filter(i -> "1".equals(i.getIndustry().getId())).toList();
        return Restful.builder().data(resourceTreeVos).build();
    }

    @Override
    public Restful create(Resource resource) {
        String accountId = TokenUtil.getTokenUserId();
        resource.setCreator(accountId);
        resource.setId(StrUtil.getPrimaryKey());
        resource.setBucket(BucketEnums.DOMAIN_BUCKET.toString());
        ResourceType resourceType = resourceTypeRepository.findByCode(ResourceTypeEnums.domain.name());
        resource.setResourceType(resourceType);
        resource.setFileName(resource.getCode() + Constants.SUFFIX_DOMAIN_INFO);
        resource.setVersion("1.00");
        long now = System.currentTimeMillis();
        resource.setCreateTime(now);
        resource.setUpdateTime(now);
        resource = resourceRepository.save(resource);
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
        return null;
    }

	@Override
	public Restful treeIndustry(List<String> skip, String condition, String id) {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeAndCodeStartingWithAndIndustry_Id(ResourceTypeEnums.domain.name(), Constants.DOMAIN_CODE_PREFIX_YW, id);
        List<ResourceTreeVo> resourceTreeVos = resources.stream().map(resource -> {
            List<ResourceTreeVo> sub = treeSubResources(resource, skip, condition, id);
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


    private List<ResourceTreeVo> treeSubResources(Resource resource, List<String> skip, String condition, String id) {
        List<Reference> references = referenceRepository.findByParent(resource);
        if (StrUtil.isNotBlank(id)) {
            references = references.stream().filter(r -> null != r.getResource().getIndustry() && id.equals(r.getResource().getIndustry().getId())).toList();
        } else {
            references = references.stream().filter(r -> null == r.getResource().getIndustry() || "1".equals(r.getResource().getIndustry().getId())).toList();
        }
        return references.stream().flatMap(reference -> {
            Resource subResource = reference.getResource();
            String typeCode = subResource.getResourceType().getCode();
            if (ObjectTypeEnums.data.name().equals(typeCode) || ObjectTypeEnums.service.name().equals(typeCode) || ObjectTypeEnums.role.name().equals(typeCode)) {
                return null;
            }
            if (CollUtil.isNotEmpty(skip) && skip.contains(typeCode)) {
                return treeSubResources(subResource, skip, condition, id).stream();
            } else {
                ResourceTreeVo subResourceTreeVo = transform(subResource);
                List<ResourceTreeVo> subChildren = treeSubResources(subResource, skip, condition, id);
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
            subResourceTreeVo.setIndustry(new Industry(industry.getId(), industry.getIndustryName()));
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
