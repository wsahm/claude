package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.entity.Maven;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.pojo.dto.PageConditionDto;
import com.sunsheen.mom.generate.pojo.dto.PageObjectLibDto;
import com.sunsheen.mom.generate.pojo.dto.source.*;
import com.sunsheen.mom.generate.pojo.dto.source.request.GetByConditionRequestDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.SceneTreeConditionDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.SelectObjectLibRequestDto;
import com.sunsheen.mom.generate.service.BaseSourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BaseSourceServiceImpl implements BaseSourceService {

    public final BaseSourceApi baseSourceApi;

    public BaseSourceServiceImpl(BaseSourceApi baseSourceApi) {
        this.baseSourceApi = baseSourceApi;
    }

    @Override
    public Restful treeFromDomain(String condition, String fromScene, String domainType) {
        ResponseEntity<BaseSourceResponse<List<DomainTreeDto>>> response = baseSourceApi.treeFromDomain(condition, fromScene, domainType,"true");
        BaseSourceResponse<List<DomainTreeDto>> domainTreeDto = response.getBody();
        return Restful.builder().msg(domainTreeDto.getMsg()).data(domainTreeDto.getData()).build();
    }

    @Override
    public Restful component() {
        ResponseEntity<BaseSourceResponse<List<ComponentDto>>> response = baseSourceApi.compPageAll();
        BaseSourceResponse<List<ComponentDto>> componentDto = response.getBody();
        return Restful.builder().msg(componentDto.getMsg()).data(componentDto.getData()).build();
    }

    @Override
    public Restful objectLib(PageObjectLibDto pageObjectLibDto) {
        SelectObjectLibRequestDto selectObjectLibRequestDto = new SelectObjectLibRequestDto();
        selectObjectLibRequestDto.setObjectLibType(pageObjectLibDto.getType());
        SelectObjectLibRequestDto.Info info = new SelectObjectLibRequestDto.Info();
        if (pageObjectLibDto.getPage() != null) {
            info.setPageIndex(pageObjectLibDto.getPage());
        }
        if (pageObjectLibDto.getLimit() != null) {
            info.setPageSize(pageObjectLibDto.getLimit());
        }
        if (StrUtil.isNotEmpty(pageObjectLibDto.getSort())) {
            info.setIsAsc(true);
        }
        if (StrUtil.isNotEmpty(pageObjectLibDto.getOrder())) {
            info.setSortBy(pageObjectLibDto.getOrder());
        }
        selectObjectLibRequestDto.setData(info);
        ResponseEntity<BaseSourceResponse<SelectObjectLibDto>> bsr = baseSourceApi.selectObjectLib(selectObjectLibRequestDto);
        BaseSourceResponse<SelectObjectLibDto> baseSourceResponse = bsr.getBody();
        SelectObjectLibDto so = baseSourceResponse.getData();
        return Restful.builder().msg(baseSourceResponse.getMsg()).count(so.getCount()).data(so.getList()).build();
    }

    @Override
    public Restful docu(String id) {
        ResponseEntity<BaseSourceResponse<List<DocuDto>>> baseSourceResponse = baseSourceApi.docu(id);
        BaseSourceResponse<List<DocuDto>> response = baseSourceResponse.getBody();
        return Restful.builder().msg(response.getMsg()).data(response.getData()).build();
    }

    @Override
    public Restful service(PageConditionDto pageConditionDto) {
        GetByConditionRequestDto conditionDto = BeanUtil.copyProperties(pageConditionDto, GetByConditionRequestDto.class);
        if (pageConditionDto.getPage() != null) {
            conditionDto.setPageIndex(pageConditionDto.getPage());
        }
        if (pageConditionDto.getLimit() != null) {
            conditionDto.setPageSize(pageConditionDto.getLimit());
        }
        if (StrUtil.isNotEmpty(pageConditionDto.getSort())) {
            conditionDto.setIsAsc(true);
        }
        if (StrUtil.isNotEmpty(pageConditionDto.getOrder())) {
            conditionDto.setSortBy(pageConditionDto.getOrder());
        }
        ResponseEntity<BaseSourceResponse<GetByConditionDto>> bsr = baseSourceApi.condition(conditionDto);
        BaseSourceResponse<GetByConditionDto> baseSourceResponse = bsr.getBody();
        GetByConditionDto gbc = baseSourceResponse.getData();
        return Restful.builder().msg(baseSourceResponse.getMsg()).count(gbc.getCount()).data(gbc.getFuncServList()).build();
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
        ResponseEntity<BaseSourceResponse<List<Maven>>> result = baseSourceApi.getMaven();
        List<Maven> list = result.getBody().getData();
        return Restful.builder().msg("获取坐标信息成功!").data(list).build();
    }

	@Override
	public Restful treeFromScene(String condition, String typeCode, boolean isAll) {
		SceneTreeConditionDto sceneTreeConditionDto = new SceneTreeConditionDto();
		sceneTreeConditionDto.setCondition(condition);
		sceneTreeConditionDto.setTypeCode(typeCode);
		sceneTreeConditionDto.setFromScene(isAll);
		ResponseEntity<BaseSourceResponse<List<DomainTreeDto>>> result = baseSourceApi.treeFromScene(sceneTreeConditionDto);
		return Restful.builder().msg("获取场景信息成功!").data(Optional.ofNullable(result.getBody().getData()).orElse(new ArrayList<>())).build();
	}
}
