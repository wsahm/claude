package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.PageService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.TransformUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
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
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class PageServiceImpl implements PageService {
    private final ResourceRepository resourceRepository;
    private final IamService iamService;
    private final StorageStrategy storageStrategy;
    private final ReferenceRepository referenceRepository;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.page.name());
        List<PageResourceVo> data = BeanUtil.copyToList(resources, PageResourceVo.class);
        return Restful.builder().data(data).count(data.size()).build();
    }
    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        int page = Math.max(resourceLimitDto.getPage() - 1, 0);
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        String code = resourceLimitDto.getCode();
        String type = resourceLimitDto.getType();
        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            if (StrUtil.isNotEmpty(name)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }
            if (StrUtil.isNotEmpty(code)) {
                list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
            }
            if (!"1".equals(type) && StrUtil.isNotEmpty(type)) {
                list.add(criteriaBuilder.equal(root.get("industry").get("id"), type));
            } else {
                list.add(criteriaBuilder.or(criteriaBuilder.isNull(root.get("industry")), criteriaBuilder.equal(root.get("industry").get("id"), "1")));
            }
            list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.page.name()));
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful<PageResourceVo> findById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.error("没有该页面！");
        }
        Resource resource = optional.get();
        PageResourceVo vo = BeanUtil.copyProperties(resource, PageResourceVo.class);
       if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
           vo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
           vo.setUploader(iamService.getUserById(resource.getCreator()).getName());
        }
        // 获取版本
        List<Resource> list = resourceRepository.findAllByCode(resource.getCode());
        vo.setVersionList(list.stream().map(r -> BeanUtil.toBean(r, PageResourceVo.class)).toList());


        // 从文件中获取
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            vo.setMainBizObject(JSON.parseObject(str, SceneMetadata.class).getSource().getMainBizObject());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.okWithData(vo);
    }

    @Override
    public Restful<ComponentTreeVo> tree() {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        List<Resource> pageList = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.page.name());
        Map<String, List<Resource>> pageGroupMap = pageList.stream().collect(Collectors.groupingBy(item -> {
            return StrUtil.isBlank(item.getDomainCode()) ? "YW.1.0006.": item.getDomainCode();
        }));
        componentTreeVo.setChildren(findChildren(pageGroupMap, resourceRepository.findAllByResourceType_code(ResourceTypeEnums.domain.name())));
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
    }

    @Override
    public Restful<?> edit(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该页面构件！").build();
        }
        Resource resource = optional.get();
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            PageMetadata dataMetadata = JSON.parseObject(str, PageMetadata.class);
            BaseMetadata.Meta meta = dataMetadata.getMeta();
            meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
            meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
            // 写入文件
            FileUtil.writeString(dataMetadata, file);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.builder().msg("修改成功！").build();
    }

    private List<ComponentTreeVo> findChildren(Map<String, List<Resource>> pageGroupMap, List<Resource> list) {
        List<ComponentTreeVo> result = new ArrayList<>();
        if (Objects.isNull(list)) {
            return result;
        }
        Map<String, List<Reference>> groupMap = referenceRepository.findByParentIn(list).stream().collect(Collectors.groupingBy(v -> v.getParent().getId()));
        for (Resource resource : list) {
            if (!resource.getResourceType().getCode().equals(ResourceTypeEnums.domain.name())
                    && !resource.getResourceType().getCode().equals(ResourceTypeEnums.subDomain.name())) {
                continue;
            }
            ComponentTreeVo componentTreeVo = new ComponentTreeVo();
            componentTreeVo.setId(resource.getId());
            componentTreeVo.setName(resource.getName());
            componentTreeVo.setIsLeaf(false);
            componentTreeVo.setChildren(new ArrayList<>());
            if (pageGroupMap.containsKey(resource.getCode())) {
                for (Resource page : pageGroupMap.get(resource.getCode())) {
                    ComponentTreeVo pageTreeVo = new ComponentTreeVo();
                    pageTreeVo.setId(page.getId());
                    pageTreeVo.setName(page.getName());
                    pageTreeVo.setIsLeaf(true);
                    pageTreeVo.setNum(1);
                    pageTreeVo.setComponentCount(1);
                    pageTreeVo.setChildren(new ArrayList<>());
                    componentTreeVo.getChildren().add(pageTreeVo);
                }
            }

            if (groupMap.containsKey(resource.getId())) {
                componentTreeVo.getChildren().addAll(findChildren(pageGroupMap, groupMap.get(resource.getId()).stream().map(Reference::getResource).toList()));
            }
            componentTreeVo.setNum(componentTreeVo.getChildren().size());
            componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
            result.add(componentTreeVo);
        }
        return result;
    }
}
