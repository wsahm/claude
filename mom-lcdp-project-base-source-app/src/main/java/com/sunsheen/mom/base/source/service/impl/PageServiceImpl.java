package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.PageService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;
import jakarta.persistence.criteria.JoinType;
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
import java.util.*;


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
        Resource resource = StrUtil.isNotBlank(resourceLimitDto.getId())?resourceRepository.findById(resourceLimitDto.getId()).orElse(null):null;

        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            // 连接Reference表满足父为空的资源
            list.add(criteriaBuilder.isNull(root.join("references", JoinType.LEFT).get("parent")));
            if (StrUtil.isNotEmpty(name)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }
            if (StrUtil.isNotEmpty(code)) {
                list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
            }
            if (StrUtil.isNotEmpty(resourceLimitDto.getId()) && Objects.nonNull(resource)) {
                List<Resource> subDomain = new ArrayList<>();
                subDomain.add(resource);
                if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
                    subDomain.addAll(referenceRepository.findByParent(resource).stream().map(Reference::getResource).toList());
                }
                Predicate predicate = root.get("domainCode").in(subDomain.stream().map(Resource::getCode).toList());
                if (resource.getCode().equals(BaseSourceConstants.OTHER_DOMAIN_CODE)) {
                    Predicate domainCode = root.get("domainCode").isNull();
                    list.add(criteriaBuilder.or(predicate, domainCode));
                }else {
                    list.add(predicate);
                }
            }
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
    public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository, ResourceTypeEnums.page, params);
        componentTreeVo.setChildren(domainTree);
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
}
