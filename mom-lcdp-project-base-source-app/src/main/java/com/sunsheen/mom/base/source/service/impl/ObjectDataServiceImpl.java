package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ObjectDataVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ObjectDataService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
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
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ObjectDataServiceImpl implements ObjectDataService {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final StorageStrategy storageStrategy;

    private final IamService iamService;

    @Override
    public Restful find(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String type = resourceLimitDto.getType();
        String name = resourceLimitDto.getName();
        String code = resourceLimitDto.getCode();
        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            if (StrUtil.isNotEmpty(name)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }
            if (StrUtil.isNotEmpty(code)) {
                list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
            }
            if (StrUtil.isNotEmpty(type)) {
                list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), type));
            } else {
                list.add(criteriaBuilder.equal(root.get("resourceType").get("parent").get("code"), ResourceTypeEnums.object.name()));
            }
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful<?> findService(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        String code = resourceLimitDto.getCode();
        Specification<Resource> specification = (root, criteriaQuery, criteriaBuilder) -> {
            // 查询条件的集合
            List<Predicate> list = new ArrayList<>();
            if (StrUtil.isNotEmpty(name)) {
                list.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }
            if (StrUtil.isNotEmpty(code)) {
                list.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
            }
            list.add(criteriaBuilder.equal(root.get("resourceType").get("parent").get("code"), BucketEnums.SERVICE_BUCKET.getValue()));
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

    @Override
    public Restful<ObjectDataVo> findObjectById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.<ObjectDataVo>builder().msg("没有该对象！").build();
        }
        Resource resource = optional.get();
        ObjectDataVo objectDataVo = BeanUtil.copyProperties(resource, ObjectDataVo.class);

        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            objectDataVo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
            objectDataVo.setUploader(iamService.getUserById(resource.getCreator()).getName());
        }

        return Restful.<ObjectDataVo>builder().data(objectDataVo).msg("获取成功！").build();
    }


    @Override
    public Restful<ObjectDataVo> findServiceById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.<ObjectDataVo>builder().msg("没有该服务！").build();
        }
        Resource resource = optional.get();
        ObjectDataVo objectDataVo = BeanUtil.copyProperties(resource, ObjectDataVo.class);

        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            objectDataVo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
            objectDataVo.setUploader(iamService.getUserById(resource.getCreator()).getName());
        }

        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            ServiceMetadata.Source source = JSON.parseObject(str, ServiceMetadata.class).getSource();
            objectDataVo.setBind(source.getBind());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.<ObjectDataVo>builder().data(objectDataVo).msg("获取成功！").build();
    }

    @Override
    public Restful<?> editObject(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该对象！").build();
        }
        Resource resource = optional.get();
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);

        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            DataMetadata dataMetadata = JSON.parseObject(str, DataMetadata.class);
            BaseMetadata.Meta meta = dataMetadata.getMeta();
            meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
            meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
            if (file.exists()) {
                file.delete();
            }
            // 创建文件
            file.createNewFile();
            // 写入文件
            Writer write = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            write.write(JSON.toJSONString(dataMetadata));
            write.flush();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.builder().msg("修改成功！").build();
    }

    @Override
    public Restful<?> editService(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该服务！").build();
        }
        Resource resource = optional.get();
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);

        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            DataMetadata dataMetadata = JSON.parseObject(str, DataMetadata.class);
            BaseMetadata.Meta meta = dataMetadata.getMeta();
            meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
            meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
            if (file.exists()) {
                file.delete();
            }
            // 创建文件
            file.createNewFile();
            // 写入文件
            Writer write = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            write.write(JSON.toJSONString(dataMetadata));
            write.flush();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.builder().msg("修改成功！").build();
    }

	@Override
	public Restful<Map<String, Integer>> findTree() {
        List<Resource> all = resourceRepository.findAll();
        Map<String, Integer> result = new HashMap<>(4);
        result.put("dataCount", new ArrayList<>(all).stream().filter(r -> BucketEnums.DATA_BUCKET.getValue().equals(r.getResourceType().getCode())).toList().size());
        result.put("serviceCount", new ArrayList<>(all).stream().filter(r -> BucketEnums.SERVICE_BUCKET.getValue().equals(r.getResourceType().getCode())).toList().size());
        result.put("roleCount", new ArrayList<>(all).stream().filter(r -> BucketEnums.ROLE_BUCKET.getValue().equals(r.getResourceType().getCode())).toList().size());
        return Restful.<Map<String, Integer>>builder().data(result).msg("获取成功！").build();
    }

}
