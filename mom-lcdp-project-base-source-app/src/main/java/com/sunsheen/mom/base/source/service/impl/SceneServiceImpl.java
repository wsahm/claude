package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ObjectData;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.SceneService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.BaseCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SceneServiceImpl implements SceneService {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final StorageStrategy storageStrategy;

    private final IamService iamService;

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
            list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.scene.name()));
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful<?> findByTree(ResourceLimitDto resourceLimitDto) {
        int page = Math.max(resourceLimitDto.getPage() - 1, 0);
        int limit = resourceLimitDto.getLimit();
        String type = StrUtil.isEmpty(resourceLimitDto.getType())? "1" : resourceLimitDto.getType();
        String id = resourceLimitDto.getId();
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {return Restful.builder().msg("没有该场景！").build();}
        Resource resource = optional.get();

        List<Resource> subDomain;
        if ((ResourceTypeEnums.scene.name().equals(resource.getResourceType().getCode()))) {
            return Restful.builder().count(1).data(List.of(resource)).build();
        } else if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
            subDomain = referenceRepository.findByParent(resource).stream().map(Reference::getResource).toList();
        } else if (ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())) {
            subDomain = List.of(resource);
        } else {
            return Restful.builder().msg("没有该场景！").build();
        }
        List<Resource> resources = getResourceFromSubDomain(subDomain, type);
        int count = resources.size();
        resources = resources.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        return Restful.builder().count(count).data(resources).build();
    }

    private List<Resource> getResourceFromSubDomain(List<Resource> subDomain, String type) {
        List<Resource> result = new ArrayList<>();
        for (Resource r : subDomain) {
            if ((null != r.getIndustry() && type.equals(r.getIndustry().getId())) || ("1".equals(type) && null == r.getIndustry())) {
                result = referenceRepository.findByParent(r).stream().map(Reference::getResource).filter(re -> !"pageComponent".equals(re.getBucket())).toList();
            }
        }
        return result;
    }

    @Override
    public Restful<SceneDetailsVo> findById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.<SceneDetailsVo>builder().msg("没有该场景！").build();
        }
        Resource resource = optional.get();
        SceneDetailsVo sceneDetailsVo = BeanUtil.copyProperties(resource, SceneDetailsVo.class);

        List<Reference> parents = referenceRepository.findByResource(resource);
        if (CollUtil.isNotEmpty(parents)) {
            sceneDetailsVo.setBelong(parents.get(0).getResource().getName());
        }
        sceneDetailsVo.setObjectData(getObjectDataMetadata(referenceRepository.findByResource_resourceType_codeInAndParent(
                Arrays.stream(ObjectTypeEnums.values()).map(ObjectTypeEnums::name).toList(), resource)));
        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            sceneDetailsVo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
            sceneDetailsVo.setUploader(iamService.getUserById(resource.getCreator()).getName());
        }

        // 从文件中获取
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            SceneMetadata.Source source = JSON.parseObject(str, SceneMetadata.class).getSource();
            sceneDetailsVo.setMainBizObject(source.getMainBizObject());
            sceneDetailsVo.setPreScene(source.getPreScene());
            sceneDetailsVo.setBizFlow(source.getBizFlow());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
			throw new RuntimeException(e);

		}
		return Restful.<SceneDetailsVo>builder().data(sceneDetailsVo).msg("获取成功！").build();
    }

    @Override
    public Restful<?> editScene(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该场景！").build();
        }
        Resource resource = optional.get();
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);

        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            SceneMetadata sceneMetadata = JSON.parseObject(str, SceneMetadata.class);
            BaseMetadata.Meta meta = sceneMetadata.getMeta();
            meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
            meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
            if (file.exists()) {
                file.delete();
            }
            // 创建文件
            file.createNewFile();
            // 写入文件
            Writer write = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            write.write(JSON.toJSONString(sceneMetadata));
            write.flush();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.builder().msg("修改成功！").build();
    }

    protected static ObjectData getObjectDataMetadata(List<Reference> references) {

        List<RoleMetadata> role = new ArrayList<>();
        List<DataMetadata> data = new ArrayList<>();
        List<ServiceMetadata> service = new ArrayList<>();
        for (Reference reference : references) {
            Resource resource = reference.getResource();
            String typeCode = resource.getResourceType().getCode();
            if (ObjectTypeEnums.data.name().equals(typeCode)) {
                DataMetadata dataMetadata = new DataMetadata();
                dataMetadata.meta = getMeta(resource);
                data.add(dataMetadata);
            } else if (ObjectTypeEnums.service.name().equals(typeCode)) {
                ServiceMetadata serviceMetadata = new ServiceMetadata();
                serviceMetadata.meta = getServiceMeta(resource);
                service.add(serviceMetadata);
            } else if (ObjectTypeEnums.role.name().equals(typeCode)) {
                RoleMetadata roleMetadata = new RoleMetadata();
                roleMetadata.meta = getMeta(resource);
                role.add(roleMetadata);
            }
        }
        return new ObjectData(role, data, service);
    }

    private static BaseMetadata.Meta getMeta(Resource resource) {
        BaseCompMetadata.Meta meta = new BaseCompMetadata.Meta();
        meta.setName(resource.getName());
        meta.setCode(resource.getCode());
        meta.setDescribe(meta.getDescribe());
        return meta;
    }

    private static ServiceMetadata.Meta getServiceMeta(Resource resource) {
        ServiceMetadata.Meta meta = new ServiceMetadata.Meta();
        meta.setName(resource.getName());
        meta.setCode(resource.getCode());
        meta.setDescribe(meta.getDescribe());
        return meta;
    }
}
