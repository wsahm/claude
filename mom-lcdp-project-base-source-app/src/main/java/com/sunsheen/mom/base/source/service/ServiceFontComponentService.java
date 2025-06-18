package com.sunsheen.mom.base.source.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import java.util.List;

public interface ServiceFontComponentService {
    Restful<ComponentTreeVo> tree();
    Restful findAll();
    Restful<List<PageComponentVo>> findAll(ComponentLimitDto limitDto);

    Restful<DownloadVo> download(String id);

    Restful<?> delete(String id);

    Restful<?> update(ResourceVo resource);

    Restful<ResourceVo> find(String id);

    String findTree() throws JsonProcessingException;
}
