package com.sunsheen.mom.base.source.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ServiceFontComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceFontComponentServiceImpl implements ServiceFontComponentService {

    private final ResourceRepository resourceRepository;

    private final ComponentGroupRepository componentGroupRepository;

    private final StorageStrategy storageStrategy;

    @Override
    public Restful<ComponentTreeVo> tree() {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        componentTreeVo.setChildren(findChildren("-1", resourceRepository.findAllByResourceType_code(ResourceTypeEnums.ServiceFont.name())));
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
    }

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.ServiceFont.name()).stream().filter(r -> !"serviceFont_base_component".equals(r.getTypeComponent())).toList();
        return Restful.builder().data(getComponentVos(resources)).build();
    }
    private List<PageComponentVo> getComponentVos(List<Resource> resources) {
        List<PageComponentVo> pageComponentVos = new ArrayList<>(resources.size());
        for (Resource resource : resources) {
            PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
            if (!"serviceFont_base_component".equals(resource.getTypeComponent())) {
                String icon = resource.getIcon();
                String fileName = resource.getFileName();
                File file = storageStrategy.getFile(BucketEnums.ICON.toString(), icon);
                if (file.exists()) {
                    byte[] fileBytes = FileUtil.readBytes(file);
                    pageComponentVo.setIcon(Base64.encode(fileBytes));
                    File pageComponentFile = storageStrategy.getFile(BucketEnums.SERVICE_FONT_BUCKET.toString(), resource.getCode(), resource.getVersion(), fileName);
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
    public Restful<List<PageComponentVo>> findAll(ComponentLimitDto limitDto) {
        return null;
    }

    private List<ComponentTreeVo> findChildren(String pid, List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources) {
        List<ComponentTreeVo> result = new ArrayList<>();
        List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "ServiceFont");
        if (children.isEmpty()) {
            List<com.sunsheen.mom.base.source.pojo.entity.Resource> pageComponent = resources.stream().filter(r -> r.getComponentParentId() != null && r.getComponentParentId().equals(pid)).toList();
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
}
