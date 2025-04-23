package com.sunsheen.mom.base.source.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.repository.ComponentGroupRepository;
import com.sunsheen.mom.base.source.repository.HotCountRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ServiceFontComponentService;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceFontComponentServiceImpl implements ServiceFontComponentService {

    private final ResourceRepository resourceRepository;

    private final ComponentGroupRepository componentGroupRepository;

    private final ApplicationContext applicationContext;

    private final HotCountRepository hotCountRepository;

    private final StorageStrategy storageStrategy;

    @Override
    public Restful<ComponentTreeVo> tree() {
        ComponentTreeVo componentTreeVo = new ComponentTreeVo();
        componentTreeVo.setId("-1");
        componentTreeVo.setName("全部构件");
        componentTreeVo.setIsLeaf(false);
        componentTreeVo.setParentId(null);
        componentTreeVo.setChildren(findChildren("-1", resourceRepository.findAllByResourceType_code(BucketEnums.SERVICE_FONT_BUCKET.toString())));
        componentTreeVo.setNum(componentTreeVo.getChildren().size());
        componentTreeVo.setComponentCount(componentTreeVo.getChildren().stream().mapToInt(ComponentTreeVo::getComponentCount).sum());
        return Restful.<ComponentTreeVo>builder().data(componentTreeVo).build();
    }

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(BucketEnums.SERVICE_FONT_BUCKET.toString());
        return Restful.builder().data(getComponentVos(resources)).build();
    }
    private List<PageComponentVo> getComponentVos(List<Resource> resources) {
        List<PageComponentVo> pageComponentVos = new ArrayList<>(resources.size());
        for (Resource resource : resources) {
            PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
            pageComponentVos.add(pageComponentVo);
        }
        return pageComponentVos;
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
            leaf = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + vagueName + '%', BucketEnums.SERVICE_FONT_BUCKET.toString());
        } else {
            leaf = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(BucketEnums.SERVICE_FONT_BUCKET.toString());
        }
        int count = leaf.size();
        List<PageComponentVo> pageComponentVos = getComponentVos(leaf);
        pageComponentVos = pageComponentVos.subList(Math.min(page * limit, count), Math.min((page + 1) * limit, count));
        return Restful.<List<PageComponentVo>>builder().count(leaf.size()).data(pageComponentVos).build();
    }

    @Override
    public Restful<DownloadVo> download(String id) {
        Optional<Resource> serviceFont = resourceRepository.findById(id);
        if (serviceFont.isEmpty()) {return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("下载失败").msg("该构件不存在!").build();}
        Resource Font = serviceFont.get();
        String bucket = BucketEnums.SERVICE_FONT_BUCKET.toString();
        if (StrUtil.isEmpty(bucket) || !applicationContext.containsBean("download" + bucket)) {
            return Restful.<DownloadVo>builder().code(Restful.CODE_ERROR).msg("打包失败").msg("[" + Font.getName() + "]此数据不支持下载").build();
        }
        DownloadStrategy downloadStrategy = applicationContext.getBean("download" + bucket, DownloadStrategy.class);
        DownloadVo downloadVo = downloadStrategy.download(id);
        addHotCount(Font);
        return Restful.<DownloadVo>builder().msg("下载成功").data(downloadVo).build();
    }

    @Override
    public Restful<?> delete(String id) {
        Optional<Resource> resource = resourceRepository.findById(id);
        if (resource.isEmpty()) {return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();}
        Resource Resource = resource.get();
        storageStrategy.removeFile(BucketEnums.SERVICE_FONT_BUCKET.toString(), Resource.getFileName());
        resourceRepository.deleteById(id);
        return Restful.ok("删除成功");
    }

    @Override
    public Restful<?> update(ResourceVo resource) {
        Optional<Resource> byId = resourceRepository.findById(resource.getId());
        if (byId.isEmpty()) {return Restful.builder().code(Restful.CODE_ERROR).msg("该构件不存在!").build();}
        Resource b = byId.get();
        if (StrUtil.isNotBlank(resource.getName())) {b.setName(resource.getName());}
        if (StrUtil.isNotBlank(resource.getDescription())) {b.setDescription(resource.getDescription());}
        resourceRepository.save(b);
        return Restful.ok("更新成功");
    }

    @Override
    public Restful<ResourceVo> find(String id) {
        Optional<Resource> byId = resourceRepository.findById(id);
        if (byId.isEmpty()) {return Restful.error("该构件不存在", null);}
        Resource resource = byId.get();
        ResourceVo resourceVo= BeanUtil.copyProperties(resource, ResourceVo.class);
        return Restful.<ResourceVo>builder().data(resourceVo).msg("获取成功").build();
    }

    @Override
    public String findTree() throws JsonProcessingException {
        List<Resource> resources=resourceRepository.findByBucket(BucketEnums.SERVICE_FONT_BUCKET.toString());
        List<String> jsonList = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        for (Resource resource : resources) {
            if (resource.getServiceTree() != null && !resource.getServiceTree().isEmpty()) {
                try {
                    String json = objectMapper.writeValueAsString(new Object[]{resource.getServiceTree()});
                    jsonList.add(json);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        String finalJsonArray = objectMapper.writeValueAsString(jsonList);
        return finalJsonArray;
    }

    private void addHotCount(Resource resource) {
        HotCount hotCount = hotCountRepository.findByName(resource.getName());
        if (null == hotCount) {
            hotCount = new HotCount();
            hotCount.setId(StrUtil.getPrimaryKey());
            hotCount.setType(resource.getBucket());
            hotCount.setCreator("default");
            hotCount.setName(resource.getName());
            hotCount.setCount(1);
        } else {
            hotCount.setCount(hotCount.getCount() + 1);
        }
        hotCountRepository.save(hotCount);
    }
    private List<Resource> findLeaf(String pid) {
        List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, BucketEnums.SERVICE_FONT_BUCKET.toString());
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
    private List<ComponentTreeVo> findChildren(String pid, List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources) {
        List<ComponentTreeVo> result = new ArrayList<>();
        List<ComponentGroup> children = componentGroupRepository.findByPidAndType(pid, "ServiceFont");
        if (children.isEmpty()) {
//            List<com.sunsheen.mom.base.source.pojo.entity.Resource> pageComponent = resources.stream().filter(r -> r.getComponentParentId() != null && r.getComponentParentId().equals(pid)).toList();
            for (Resource r : resources) {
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
