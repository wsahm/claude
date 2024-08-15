package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.PageComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import com.sunsheen.mom.common.pojo.metadata.component.PageCombineComponentMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PageComponentServiceImpl implements PageComponentService {

    private final ResourceRepository resourceRepository;

    public final StorageStrategy storageStrategy;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageComponent.name());
        List<PageComponentVo> pageComponentVos = new ArrayList<>();
        for (Resource resource : resources) {
            PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
            String icon = resource.getIcon();
            String fileName = resource.getFileName();
            File file = storageStrategy.getFile(BucketEnums.ICON.toString(), icon);
            byte[] fileBytes = FileUtil.readBytes(file);
            pageComponentVo.setIcon(Base64.encode(fileBytes));
            File pageComponentFile = storageStrategy.getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(), resource.getCode(), resource.getVersion(), fileName);
            PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
            PageComponentsTreeMetadata pageComponentsTreeMetadata = pageCombineComponentMetadata.getSource().getPageComponentsMetadata();
            pageComponentVo.setContent(JSON.toJSONString(pageComponentsTreeMetadata));
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
            pageComponentVos.add(pageComponentVo);
        }
        return Restful.builder().data(pageComponentVos).build();
    }

	@Override
	public Restful<List<PageComponentVo>> findAll(BaseLimitDto limitDto) {
        List<Resource> resources;
        if (StrUtil.isEmpty(limitDto.getName())) {
            resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageComponent.name(), PageRequest.of(limitDto.getPage() - 1, limitDto.getLimit()));
        } else {
            resources = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + limitDto.getName() + '%', ResourceTypeEnums.pageComponent.name(), PageRequest.of(limitDto.getPage() - 1, limitDto.getLimit()));
        }
        List<PageComponentVo> pageComponentVos = new ArrayList<>();
        for (Resource resource : resources) {
            PageComponentVo pageComponentVo = BeanUtil.copyProperties(resource, PageComponentVo.class);
            String icon = resource.getIcon();
            String fileName = resource.getFileName();
            File file = storageStrategy.getFile(BucketEnums.ICON.toString(), icon);
            byte[] fileBytes = FileUtil.readBytes(file);
            pageComponentVo.setIcon(Base64.encode(fileBytes));
            File pageComponentFile = storageStrategy.getFile(BucketEnums.PAGE_COMPONENT_BUCKET.toString(), resource.getCode(), resource.getVersion(), fileName);
            PageCombineComponentMetadata pageCombineComponentMetadata = FileUtil.readJsonToBean(pageComponentFile, PageCombineComponentMetadata.class);
            PageComponentsTreeMetadata pageComponentsTreeMetadata = pageCombineComponentMetadata.getSource().getPageComponentsMetadata();
            pageComponentVo.setContent(JSON.toJSONString(pageComponentsTreeMetadata));
            pageComponentVo.setResourceType(resource.getResourceType().getCode());
            pageComponentVos.add(pageComponentVo);
        }
        return Restful.<List<PageComponentVo>>builder().data(pageComponentVos).build();
	}
}
