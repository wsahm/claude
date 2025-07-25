package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.vo.ResourceTreeVo;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.source.BaseSourceResponse;
import com.sunsheen.mom.generate.service.BaseSourceService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class BaseSourceServiceImpl implements BaseSourceService {

    public final BaseSourceApi baseSourceApi;

    public BaseSourceServiceImpl(BaseSourceApi baseSourceApi) {
        this.baseSourceApi = baseSourceApi;
    }

    @Override
    public Restful treeFromDomain() {
        List<String> skip = Arrays.asList("page", "pageFlow", "sceneUnit", "pageComponent", "serviceAssemble");
        Restful<List<ResourceTreeVo>> response = baseSourceApi.treeFromDomain(skip).getBody();
        List<ResourceTreeVo> domainTreeDto = response.getData();
        return Restful.builder().msg(response.getMsg()).data(domainTreeDto).build();
    }

    @Override
    public Restful findObject(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        ResponseEntity<Restful> bsr = baseSourceApi.findObjectData(page, limit, name, null);
        Restful restful = bsr.getBody();
        return Restful.builder().msg(restful.getMsg()).count(restful.getCount()).data(restful.getData()).build();
    }

    @Override
    public Restful dataObject(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        ResponseEntity<Restful> bsr = baseSourceApi.findObjectData(page, limit, name, "data");
        Restful restful = bsr.getBody();
        return Restful.builder().msg(restful.getMsg()).count(restful.getCount()).data(restful.getData()).build();
    }

    @Override
    public Restful service(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        ResponseEntity<Restful> bsr = baseSourceApi.findObjectData(page, limit, name, "service");
        Restful restful = bsr.getBody();
        return Restful.builder().msg(restful.getMsg()).count(restful.getCount()).data(restful.getData()).build();
    }

    @Override
    public Restful role(ResourceLimitDto resourceLimitDto) {
        int page = resourceLimitDto.getPage();
        int limit = resourceLimitDto.getLimit();
        String name = resourceLimitDto.getName();
        ResponseEntity<Restful> bsr = baseSourceApi.findObjectData(page, limit, name, "role");
        Restful restful = bsr.getBody();
        return Restful.builder().msg(restful.getMsg()).count(restful.getCount()).data(restful.getData()).build();
    }

    @Override
    public Restful maven(MavenDto mavenDto) {
        ResponseEntity<BaseSourceResponse<Object>> result = baseSourceApi.uploadMaven(mavenDto);
        if (result.getBody().getCode() == 200) {
            return Restful.builder().msg("上传坐标信息成功!").build();
        } else {
            return Restful.builder().code(Restful.CODE_ERROR).msg("上传坐标信息失败!").build();
        }
    }

    @Override
    public Restful getMaven() {
        ResponseEntity<BaseSourceResponse<List<MavenDto>>> result = baseSourceApi.getMaven();
        List<MavenDto> list = result.getBody().getData();
        return Restful.builder().msg("获取坐标信息成功!").data(list).build();
    }

    @Override
    public Restful treeFromScene() {
        List<String> skip = Arrays.asList("pageComponent");
        Restful<List<ResourceTreeVo>> response = baseSourceApi.treeFromDomain(skip).getBody();
        return Restful.builder().msg("获取场景信息成功!").data(Optional.ofNullable(response.getData()).orElse(new ArrayList<>())).build();
    }

    @Override
    public Restful pageFlowList() {
        ResponseEntity<Restful> response = baseSourceApi.flowList();
        return response.getBody();
    }

	@Override
	public Restful<?> pageFlowComponent() {
        ResponseEntity<Restful<?>> result = baseSourceApi.findAllPageFlowComponent();
        return result.getBody();
	}

    @Override
    public Resource pageFlowBaseJs() {
	    return baseSourceApi.findBaseJs();
    }
}
