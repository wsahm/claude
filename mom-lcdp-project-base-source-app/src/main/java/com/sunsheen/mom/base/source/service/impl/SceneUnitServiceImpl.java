package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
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
import java.util.*;

import static com.sunsheen.mom.base.source.service.impl.SceneServiceImpl.getObjectDataMetadata;

@Slf4j
@Service
@RequiredArgsConstructor
public class SceneUnitServiceImpl implements SceneUnitService {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final StorageStrategy storageStrategy;

    private final IamService iamService;

    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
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
            list.add(criteriaBuilder.equal(root.get("resourceType").get("code"), ResourceTypeEnums.sceneUnit.name()));
            // 转数组
            return criteriaBuilder.and(list.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(page < 1 ? 0 : page - 1, limit, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Resource> resources = resourceRepository.findAll(specification, pageable);
        return Restful.builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
    }

	@Override
	public Restful<SceneUnitDetailsVo> findById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.<SceneUnitDetailsVo>builder().msg("没有该场景单元！").build();
        }
        Resource resource = optional.get();
        SceneUnitDetailsVo sceneUnitDetailsVo = BeanUtil.copyProperties(resource, SceneUnitDetailsVo.class);
        sceneUnitDetailsVo.setPages(referenceRepository.findByParent(resource).stream().map(Reference::getResource).filter(r -> ResourceTypeEnums.page.name().equals(r.getBucket())).toList());

        sceneUnitDetailsVo.setObjectData(getObjectDataMetadata(referenceRepository.findByResource_resourceType_codeInAndParent(
                Arrays.stream(ObjectTypeEnums.values()).map(ObjectTypeEnums::name).toList(), resource)));
        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            sceneUnitDetailsVo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
            sceneUnitDetailsVo.setUploader(iamService.getUserById(resource.getCreator()).getName());
        }

        // 从文件中获取
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            sceneUnitDetailsVo.setMainBizObject(JSON.parseObject(str, SceneMetadata.class).getSource().getMainBizObject());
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
        String type = StrUtil.isEmpty(resourceLimitDto.getType())? "1" : resourceLimitDto.getType();
        String id = resourceLimitDto.getId();
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {return Restful.builder().msg("没有该场景单元！").build(); }
        Resource resource = optional.get();

        List<Resource> subDomain;
        List<Resource> scenes;
        if ((ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode()))) {
            return Restful.builder().count(1).data(List.of(resource)).build();
        } else if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
            subDomain = referenceRepository.findByParent(resource).stream().map(Reference::getResource).toList();
            scenes = getResourceByParent(subDomain, type);
        } else if (ResourceTypeEnums.subDomain.name().equals(resource.getResourceType().getCode())) {
            scenes = getResourceByParent(List.of(resource), type);
        } else if (ResourceTypeEnums.scene.name().equals(resource.getResourceType().getCode())) {
            scenes = List.of(resource);
        } else {
            return Restful.builder().msg("没有该场景单元！").build();
        }
        List<Resource> resources = getResourceByParent(scenes, type);
        int count = resources.size();
        resources = resources.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        return Restful.builder().count(count).data(resources).build();
    }

    private List<Resource> getResourceByParent(List<Resource> subDomain, String type) {
        List<Resource> result = new ArrayList<>();
        for (Resource r : subDomain) {
            if ((null != r.getIndustry() && type.equals(r.getIndustry().getId())) || ("1".equals(type) && null == r.getIndustry())) {
                result = referenceRepository.findByParent(r).stream().map(Reference::getResource).filter(re -> !"pageComponent".equals(re.getBucket()) && !"object".equals(re.getBucket()) && !"data".equals(re.getBucket()) && !"role".equals(re.getBucket()) && !"service".equals(re.getBucket())).toList();
            }
        }
        return result;
    }

}
