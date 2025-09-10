package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.AssembleDetailsVo;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.AssembleComponentService;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.service.ResourceService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssembleComponentServiceImpl implements AssembleComponentService {
    private final ResourceRepository resourceRepository;
    private final IamService iamService;
    private final StorageStrategy storageStrategy;

    private final Pattern paramPattern = Pattern.compile(
            "ParamItem\\s*\\(\\s*type\\s*=\\s*\"([^\"]+)\"\\s*,\\s*name\\s*=\\s*\"([^\"]+)\"\\s*,\\s*comment\\s*=\\s*\"([^\"]*)\"\\s*\\)"
    );
    private final Pattern returnPattern = Pattern.compile(
            "ReturnItem\\s*\\(\\s*type\\s*=\\s*\"([^\"]+)\"\\s*,\\s*name\\s*=\\s*\"([^\"]+)\"\\s*,\\s*comment\\s*=\\s*\"([^\"]*)\"\\s*\\)"
    );
    private final ReferenceRepository referenceRepository;
    private final ResourceService resourceService;

    @Override
    public Restful<?> findAll() {
        List<Resource> list = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.assemble.name());
        return Restful.okWithData(list);
    }

    @Override
    public Restful<?> find(ComponentLimitDto limitDto) {
        int page = limitDto.getPage();
        int limit = limitDto.getLimit();
        String name = limitDto.getName();
        String code = limitDto.getCode();
        String type = limitDto.getType();

        // 创建分页和排序
        PageRequest pageRequest = PageRequest.of(
                page < 1 ? 0 : page - 1,
                limit,
                Sort.by(Sort.Direction.DESC, "createTime")
        );
        Resource resource = StrUtil.isNotBlank(limitDto.getId())?resourceRepository.findById(limitDto.getId()).orElse(null):null;

        // 构建查询条件
        Specification<Resource> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // 固定条件：资源类型为assemble
            predicates.add(criteriaBuilder.equal(
                    root.get("resourceType").get("code"),
                    ResourceTypeEnums.assemble.name()
            ));
            if (StrUtil.isNotEmpty(limitDto.getId()) && Objects.nonNull(resource)
                    && !resource.getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())) {
                List<Resource> subDomain = new ArrayList<>();
                subDomain.add(resource);
                if (ResourceTypeEnums.domain.name().equals(resource.getResourceType().getCode())) {
                    subDomain.addAll(referenceRepository.findByParent(resource).stream().map(Reference::getResource).toList());
                }
                Predicate predicate = root.get("domainCode").in(subDomain.stream().map(Resource::getCode).toList());
                if (resource.getCode().equals(BaseSourceConstants.OTHER_DOMAIN_CODE)) {
                    Predicate domainCode = root.get("domainCode").isNull();
                    predicates.add(criteriaBuilder.or(predicate, domainCode));
                }else {
                    predicates.add(predicate);
                }

            }
            // 添加名称模糊查询条件（如果name不为空）
            if (StringUtils.isNotBlank(name)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                ));
            }
            if (StrUtil.isNotBlank(code)) {
                predicates.add(criteriaBuilder.like(root.get("code"), "%" + code + "%"));
            }
            if (StrUtil.isNotEmpty(limitDto.getId()) && Objects.nonNull(resource)
                    && resource.getResourceType().getCode().equals(ResourceTypeEnums.assemble.name())) {
                predicates.add(criteriaBuilder.equal(root.get("id"), limitDto.getId()));
            }
            // 行业
            if (StrUtil.isNotEmpty(type)) {
                boolean b = BaseSourceConstants.DEFAULT_INDUSTRY.stream().anyMatch(industry -> Objects.equals(industry.getId(), type));
                Predicate predicate = criteriaBuilder.equal(root.get("industry").get("id"), type);
                // 如果是标准行业则需要查询行业为null的资源
                if (b) {
                    predicate = criteriaBuilder.or(criteriaBuilder.isNull(root.get("industry")), predicate);
                }
                predicates.add(predicate);
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        // 执行查询
        Page<Resource> resources = resourceRepository.findAll(spec, pageRequest);

        return Restful.builder()
                .count((int) resources.getTotalElements())
                .data(resources.getContent())
                .build();
    }

    @Override
    public Restful<?> findById(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.ok("");
        }
        Resource resource = optional.get();
        // 获取元数据
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        if (!file.exists()) {
            return Restful.builder().msg("元数据不存在！").build();
        }
        ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
        AssembleDetailsVo vo = BeanUtil.copyProperties(resource, AssembleDetailsVo.class);
        if (Objects.isNull(metadata.getSource())) {
            return Restful.okWithData(vo);
        }

        String content = metadata.getSource().getContent();
        // 解析该文件内容获取响应和请求参数
        List<Map<String, Object>> params = matchingParams(content, paramPattern);
        List<Map<String, Object>> returns = matchingParams(content, returnPattern);
        vo.setParams(params);
        vo.setReturns(returns);
        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            vo.setUploader(BaseSourceConstants.DEFAULT_USER);
        } else {
            IamAccountDto dto = iamService.getUserById(resource.getCreator());
            if (Objects.nonNull(dto)) {
                vo.setUploader(dto.getName());
            }
        }
        return Restful.okWithData(vo);
    }

    private List<Map<String, Object>> matchingParams(String content, Pattern pattern) {
        if (StrUtil.isBlank(content)) {
            return Collections.emptyList();
        }
        Matcher paramMatcher = pattern.matcher(content);
        List<Map<String, Object>> params = new ArrayList<>();
        while (paramMatcher.find()) {
            String type = paramMatcher.group(1);
            String name = paramMatcher.group(2);
            String comment = paramMatcher.group(3);
            params.add(Map.of("type", type, "name", name, "comment", comment));
        }
        return params;
    }

    @Override
    @Transactional
    public Restful<?> edit(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该服务组件！").build();
        }
        Resource resource = optional.get();
        if (!ResourceTypeEnums.assemble.name().equals(resource.getResourceType().getCode())) {
            return Restful.error("修改的组件不是服务组件");
        }
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);

        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(),
                resource.getFileName());
        try {
            String str = FileUtils.readFileToString(file, "UTF-8");
            ServiceAssembleMetadata metadata = JSON.parseObject(str, ServiceAssembleMetadata.class);
            BaseMetadata.Meta meta = metadata.getMeta();
            meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
            meta.setName(Optional.ofNullable(name).orElse(meta.getName()));
            if (file.exists()) {
                file.delete();
            }
            // 创建文件
            file.createNewFile();
            // 写入文件
            Writer write = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            write.write(JSON.toJSONString(metadata));
            write.flush();
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return Restful.builder().msg("修改成功！").build();
    }

    @Override
    public Restful<?> tree(TreeQueryParams params) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        List<ComponentTreeVo> domainTree = DataUtil.getDomainTree(resourceRepository, referenceRepository, ResourceTypeEnums.assemble, params);
        componentTreeVo.setChildren(domainTree);
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());

        return Restful.okWithData(componentTreeVo);
    }
}
