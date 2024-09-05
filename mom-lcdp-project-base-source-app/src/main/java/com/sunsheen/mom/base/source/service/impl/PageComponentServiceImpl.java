package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.PageComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PageComponentServiceImpl implements PageComponentService {

    private final ResourceRepository resourceRepository;

    private final ComponentGroupRepository componentGroupRepository;

    private final StorageStrategy storageStrategy;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageComponent.name()).stream().filter(r -> !"page_base_component".equals(r.getTypeComponent())).toList();
        return Restful.builder().data(getComponentVos(resources)).build();
    }

	@Override
	public Restful<List<PageComponentVo>> findAll(ComponentLimitDto limitDto) {
        int page = Math.max(limitDto.getPage() - 1, 0);
        int limit = limitDto.getLimit();
        String pid = limitDto.getId();
        String vagueName = limitDto.getName();
        List<Resource> leaf;
        if (StrUtil.isNotEmpty(pid)) {
            leaf = findLeaf(pid);
            if (StrUtil.isNotEmpty(vagueName)) {
                leaf = leaf.stream().filter(r -> r.getName().contains(vagueName)).toList();
            }
        } else if (StrUtil.isNotEmpty(vagueName)) {
            leaf = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + vagueName + '%', ResourceTypeEnums.pageComponent.name());
        } else {
            leaf = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageComponent.name());
        }
        int count = leaf.size();
        List<PageComponentVo> pageComponentVos = getComponentVos(leaf);
        pageComponentVos = pageComponentVos.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        return Restful.<List<PageComponentVo>>builder().count(leaf.size()).data(pageComponentVos).build();
	}

    private List<PageComponentVo> getComponentVos(List<Resource> resources) {
        List<PageComponentVo> pageComponentVos = new ArrayList<>(resources.size());
        for (Resource resource : resources) {
            PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
            if (!"page_base_component".equals(resource.getTypeComponent())) {
                String icon = resource.getIcon();
                String fileName = resource.getFileName();
                File file = storageStrategy.getFile(BucketEnums.ICON.toString(), icon);
                if (file.exists()) {
                    byte[] fileBytes = FileUtil.readBytes(file);
                    pageComponentVo.setIcon(Base64.encode(fileBytes));
                    File pageComponentFile = storageStrategy.getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(), resource.getCode(), resource.getVersion(), fileName);
                    if (pageComponentFile.exists()) {
                        PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
                        PageComponentsTreeMetadata pageComponentsTreeMetadata = pageCombineComponentMetadata.getSource().getPageComponentsMetadata();
                        pageComponentVo.setProjectName(pageComponentsTreeMetadata.getProjectName());
                        pageComponentVo.setContent(JSON.toJSONString(pageComponentsTreeMetadata));
                    }
                }
            }
            pageComponentVos.add(pageComponentVo);
        }
        return pageComponentVos;
    }

    @Override
	public Restful<?> findDetails(String id) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {return Restful.builder().msg("没有该页面组件！").build();}
        Resource resource = optional.get();
        PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
        if (!"page_base_component".equals(resource.getTypeComponent())) {
            File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
            pageComponentVo.setIcon(Base64.encode(FileUtil.readBytes(file)));
            File pageComponentFile = storageStrategy.getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(), resource.getCode(), resource.getVersion(), resource.getFileName());
            PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
            PageComponentsTreeMetadata pageComponentsTreeMetadata = pageCombineComponentMetadata.getSource().getPageComponentsMetadata();
            pageComponentVo.setContent(JSON.toJSONString(pageComponentsTreeMetadata));
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
        }
        return Restful.builder().data(pageComponentVo).build();
	}

	@Override
	public Restful<ComponentTreeVo> tree() {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        componentTreeVo.setChildren(findChildren("-1", resourceRepository.findAllByResourceType_code(ResourceTypeEnums.pageComponent.name())));
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
    }

    private List<Resource> findLeaf(String pid) {
        List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "page");
        if (children.isEmpty()) {
            return resourceRepository.findByComponentParentId(pid);
        } else {
            List<Resource> result = new ArrayList<>();
            for (ComponentGroup c : children) {
                result.addAll(findLeaf(c.getId()));
            }
            return result;
        }
    }

    private List<ComponentTreeVo> findChildren(String pid, List<Resource> resources) {
        List<ComponentTreeVo> result = new ArrayList<>();
        List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "page");
        if (children.isEmpty()) {
            List<Resource> pageComponent = resources.stream().filter(r -> r.getComponentParentId() != null && r.getComponentParentId().equals(pid)).toList();
            for (Resource r : pageComponent) {
                ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                componentTreeVo.setId(r.getId());
                componentTreeVo.setName(r.getName());
                componentTreeVo.setParentId(r.getComponentParentId());
                componentTreeVo.setNum(0);
                componentTreeVo.setComponentCount(1);
                componentTreeVo.setIsLeaf(true);
                result.add(componentTreeVo);
            }
        } else {
            for (ComponentGroup c : children) {
                ComponentTreeVo componentTreeVo = new ComponentTreeVo();
                componentTreeVo.setId(c.getId());
                componentTreeVo.setName(c.getName());
                componentTreeVo.setParentId(c.getPid());
                componentTreeVo.setIsLeaf(false);
                componentTreeVo.setChildren(findChildren(c.getId(), resources));
                componentTreeVo.setNum(componentTreeVo.getChildren().size());
                componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
                result.add(componentTreeVo);
            }
        }
        return result;
    }

    @Override
    public Restful<?> edit(String id, String name, String description) {
        Optional<Resource> optional = resourceRepository.findById(id);
        if (optional.isEmpty()) {return Restful.builder().msg("没有该页面构件！").build();}
        Resource resource = optional.get();
        resource.setName(Optional.ofNullable(name).orElse(resource.getName()));
        resource.setDescription(Optional.ofNullable(description).orElse(resource.getDescription()));
        resourceRepository.save(resource);
        if (!"page_base_component".equals(resource.getTypeComponent())) {
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            try {
                String str = FileUtils.readFileToString(file, "UTF-8");
                PageCombineComponentMetadata dataMetadata = JSON.parseObject(str, PageCombineComponentMetadata.class);
                BaseMetadata.Meta meta = dataMetadata.getMeta();
                meta.setDescribe(Optional.ofNullable(description).orElse(meta.getDescribe()));
                if (file.exists()) {file.delete();}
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
}
