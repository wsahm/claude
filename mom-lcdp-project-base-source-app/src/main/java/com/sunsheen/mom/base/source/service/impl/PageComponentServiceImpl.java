package com.sunsheen.mom.base.source.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.service.IamService;
import com.sunsheen.mom.base.source.utils.DataUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.repository.ResourceTypeRepository;
import com.sunsheen.mom.base.source.service.PageComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.TransformUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PageComponentServiceImpl implements PageComponentService {

    private final ResourceRepository resourceRepository;

    private final ResourceTypeRepository resourceTypeRepository;

    private final StorageStrategy storageStrategy;

    private final IamService iamService;
    private final ReferenceRepository referenceRepository;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository
                .findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageCombineComponent.name());
        List<PageComponentVo> data = TransformUtil.transform(resources);
        return Restful.builder().data(data).count(data.size()).build();
    }

    @Override
    public Restful<List<PageComponentVo>> findAll(ComponentLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        String pCode = limitDto.getCode();
        String vagueName = limitDto.getName();
        List<Resource> leaf;
        if (StrUtil.isNotEmpty(pCode)) {
            leaf = findLeaf(pCode);
            if (StrUtil.isNotEmpty(vagueName)) {
                leaf = leaf.stream().filter(r -> r.getName().contains(vagueName)).toList();
            }
        } else if (StrUtil.isNotEmpty(vagueName)) {
            leaf = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + vagueName + '%', ResourceTypeEnums.pageBaseComponent.name());
            // 只显示基础构件
            /*leaf = resourceRepository.findAllByNameLikeAndBucketOrderByUpdateTimeDesc('%' + vagueName + '%',
                    ResourceTypeEnums.pageComponent.name());*/
        } else {
            leaf = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageBaseComponent.name());
//            leaf = resourceRepository.findAllByBucketOrderByUpdateTimeDesc(ResourceTypeEnums.pageComponent.name());
        }
        int count = leaf.size();
        List<PageComponentVo> pageComponentVos = TransformUtil.transform(leaf);
        pageComponentVos = pageComponentVos.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        return Restful.<List<PageComponentVo>>builder().count(leaf.size()).data(pageComponentVos).build();
    }

    @Override
    public Restful<?> findDetails(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {
            return Restful.builder().msg("没有该页面组件！").build();
        }
        Resource resource = optional.get();

        PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
        if (!ResourceTypeEnums.pageBaseComponent.name().equals(resource.getResourceType().getCode())) {
            File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
            if (file.exists()) {
                pageComponentVo.setIcon(Base64.encode(FileUtil.readBytes(file)));
            }
            File pageComponentFile = storageStrategy.getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(),
                    resource.getCode(), resource.getVersion(), resource.getFileName());
            PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile,
                    PageCombineComponentMetadata.class);
            PageComponentsMetadata pageComponentsMetadata = pageCombineComponentMetadata.getSource()
                    .getPageComponentsMetadata();
            pageComponentVo.setContent(JSON.toJSONString(pageComponentsMetadata));
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
        }
        // 获取版本
        List<Resource> list = resourceRepository.findAllByCode(resource.getCode());
        pageComponentVo.setVersionList(list.stream().map(r -> BeanUtil.toBean(r, PageComponentVo.class)).toList());

        if (null == resource.getCreator() || BaseSourceConstants.DEFAULT_USER.equals(resource.getCreator())) {
            pageComponentVo.setUploader(BaseSourceConstants.DEFAULT_USER);
            return Restful.okWithData(pageComponentVo);
        }

        IamAccountDto dto = iamService.getUserById(resource.getCreator());
        if (Objects.nonNull(dto)) {
            pageComponentVo.setUploader(dto.getName());
        }

        return Restful.okWithData(pageComponentVo);
    }

    @Override
    public Restful<ComponentTreeVo> tree(TreeQueryParams params) {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        componentTreeVo.setChildren(findChildren(ResourceTypeEnums.pageComponent.name(),
                resourceRepository.findAllByResourceType_code(ResourceTypeEnums.pageBaseComponent.name())));
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(
                componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
    }

    private List<Resource> findLeaf(String pCode) {
        List<ResourceType> children = resourceTypeRepository.findByParent_code(pCode);
        if (children.isEmpty()) {
            return resourceRepository.findAllByResourceType_code(pCode);
        } else {
            List<Resource> result = new ArrayList<>();
            for (ResourceType c : children) {
                result.addAll(findLeaf(c.getCode()));
            }
            return result;
        }
    }

    private List<ComponentTreeVo> findChildren(String pid, List<Resource> resources) {
        List<ComponentTreeVo> result = new ArrayList<>();

        ResourceType resourceType = resourceTypeRepository.findByCode(pid);
        List<ResourceType> secondResourceTypes = resourceTypeRepository.findByParent(resourceType);

        if (CollUtil.isEmpty(secondResourceTypes)) {
            List<Resource> pageComponent = resources.stream().filter(r -> r.getResourceType().getCode().equals(pid))
                    .toList();
            for (Resource r : pageComponent) {
                ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                componentTreeVo.setId(r.getId());
                componentTreeVo.setName(r.getName());
                componentTreeVo.setParentId(pid);
                componentTreeVo.setNum(0);
                componentTreeVo.setComponentCount(1);
                componentTreeVo.setIsLeaf(true);
                result.add(componentTreeVo);
            }
        } else {
            for (ResourceType c : secondResourceTypes) {
                // 组合组件不显示
                if (c.getCode().equals(ResourceTypeEnums.pageCombineComponent.name())) {
                    continue;
                }
                ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                componentTreeVo.setId(c.getCode());
                componentTreeVo.setName(c.getName());
                componentTreeVo.setParentId(pid);
                componentTreeVo.setIsLeaf(false);
                componentTreeVo.setChildren(findChildren(c.getCode(), resources));
                componentTreeVo.setNum(componentTreeVo.getChildren().size());
                componentTreeVo.setComponentCount(
                        componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
                result.add(componentTreeVo);
            }
        }
        return result;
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
        if (!ResourceTypeEnums.pageBaseComponent.name().equals(resource.getResourceType().getCode())) {
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(),
                    resource.getFileName());
            try {
                String str = FileUtils.readFileToString(file, "UTF-8");
                PageCombineComponentMetadata dataMetadata = JSON.parseObject(str, PageCombineComponentMetadata.class);
                BaseMetadata.Meta meta = dataMetadata.getMeta();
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
        }
        return Restful.builder().msg("修改成功！").build();
    }

    @Override
    public Restful<?> findPageFlow(String pageId) {
        Resource resource = resourceRepository.findById(pageId).orElseThrow(() -> new DasException("该页面不存在"));
        List<Reference> list = referenceRepository.findByParent(resource);
        return Restful.okWithData(list.stream().map(Reference::getResource).toList());
    }
}
