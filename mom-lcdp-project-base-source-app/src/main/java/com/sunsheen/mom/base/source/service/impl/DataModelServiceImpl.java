package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DaraModelDetailsVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.DataModelService;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import jakarta.annotation.Resource;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DataModelServiceImpl implements DataModelService {
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private ResourceService resourceService;
    @Resource(name = "disk-storage")
    private StorageStrategy storageStrategy;
    @Resource
    private IamService iamService;
    @Autowired
    private ReferenceRepository referenceRepository;

    @Override
    public Restful list() {
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.dataModel.name());
        return Restful.builder().data(resources).count(resources.size()).build();
    }

    @Override
    public Restful<?> findPage(ComponentLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        String vagueName = limitDto.getName();
        String industryId = limitDto.getIndustryId();

        com.sunsheen.mom.base.source.pojo.entity.Resource resource = StrUtil.isNotBlank(limitDto.getType())?resourceRepository.findById(limitDto.getType()).orElse(null):null;

        Specification<com.sunsheen.mom.base.source.pojo.entity.Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> list = new ArrayList<>();
            Predicate typeCode = criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.dataModel.name());
            list.add(typeCode);
            if (StrUtil.isNotEmpty(limitDto.getType()) && Objects.nonNull(resource)
                    && !resource.getResourceType().getCode().equals(ResourceTypeEnums.dataModel.name())) {
                List<com.sunsheen.mom.base.source.pojo.entity.Resource> subDomain = new ArrayList<>();
                subDomain.add(resource);
                if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
                    subDomain.addAll(referenceRepository.findByParent(resource).stream().map(Reference::getResource).toList());
                }
                Predicate predicate = root.get("domainCode").in(subDomain.stream().map(com.sunsheen.mom.base.source.pojo.entity.Resource::getCode).toList());
                if (resource.getCode().equals(BaseSourceConstants.OTHER_DOMAIN_CODE)) {
                    Predicate domainCode = root.get("domainCode").isNull();
                    list.add(criteriaBuilder.or(predicate, domainCode));
                }else {
                    list.add(predicate);
                }
            }
            if (StrUtil.isNotEmpty(vagueName)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + vagueName + "%"));
            }
            if (StrUtil.isNotEmpty(limitDto.getType()) && Objects.nonNull(resource)
                    && ResourceTypeEnums.dataModel.name().equals(resource.getResourceType().getCode())) {
                list.add(criteriaBuilder.equal(root.get("id"), limitDto.getType()));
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
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Page<?> leaf = resourceRepository.findAll(specification, PageRequest.of(page, limit));

        return Restful.builder().count((int) leaf.getTotalElements()).data(leaf.getContent()).build();
    }

    @Override
    public Restful<?> tree(TreeQueryParams params) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository, ResourceTypeEnums.dataModel, params);
        componentTreeVo.setChildren(domainTree);
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());

        return Restful.okWithData(componentTreeVo);
    }

    @Override
    @Transactional
    public Restful<?> editDataModel(ResourceVo vo) {
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceRepository.findById(vo.getId()).orElseThrow(() -> new DasException("数据模型不存在"));
        resourceService.update(vo);
        // 更新数据模型info中的对应信息
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        if (!file.exists()) {
            throw new DasException("数据模型info文件不存在");
        }
        DataModelMetadata metadata = FileUtil.readJsonToBean(file, DataModelMetadata.class);
        if (StrUtil.isNotEmpty(vo.getName())) {
            metadata.getMeta().setName(vo.getName());
        }
        if (StrUtil.isNotEmpty(vo.getDescription())) {
            metadata.getMeta().setDescribe(resource.getDescription());
        }
        FileUtil.writeString(metadata, file);

        return Restful.ok("更新成功");
    }

    @Override
    public Restful<?> findById(String id) {
        Optional<com.sunsheen.mom.base.source.pojo.entity.Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.ok("");
        }
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = optional.get();
        DaraModelDetailsVo vo = BeanUtil.copyProperties(resource, DaraModelDetailsVo.class);
        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            vo.setUploader(BaseSourceConstants.DEFAULT_USER);
            return Restful.okWithData(vo);
        }
        IamAccountDto dto = iamService.getUserById(resource.getCreator());
        if (Objects.nonNull(dto)) {
            vo.setUploader(dto.getName());
        }
        return Restful.builder().data(vo).msg("获取成功").build();
    }
}
