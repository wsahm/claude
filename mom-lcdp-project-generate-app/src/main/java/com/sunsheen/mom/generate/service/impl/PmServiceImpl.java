package com.sunsheen.mom.generate.service.impl;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;
import com.sunsheen.mom.generate.service.PmService;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;

import cn.hutool.core.io.resource.ResourceUtil;

@Service
public class PmServiceImpl implements PmService {

	private final PmApi pmApi;

	private final TemplateStrategy templateStrategy;

	public PmServiceImpl(@Nullable PmApi pmApi,
			@Qualifier(ProjectConstants.DEFAULT_CREATE_DEFINITION_JSON) TemplateStrategy templateStrategy) {
		this.pmApi = pmApi;
		this.templateStrategy = templateStrategy;
	}

	@Override
	public Restful createDefinition(DefinitionDto definitionDto) {
		String uniqueKey = "newProcess_" + new Date().getTime();
		String template = ResourceUtil
				.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.DEFAULT_CREATE_DEFINITION_JSON);
		template = templateStrategy.replace(template, null, definitionDto.getName());
		DefinitionDto.DefinitionContentDto definitionContentDto = JSON.parseObject(template,
				DefinitionDto.DefinitionContentDto.class);
		definitionDto.setState(1);
		definitionDto.setVersion(1);
		definitionDto.setUniquekey(uniqueKey);
		definitionDto.setParams(null);
		definitionDto.setContent(JSON.toJSONString(definitionContentDto));
		definitionDto.setId("");
		ResponseEntity<PmResponse> responseEntity = pmApi.createDefinition(definitionDto);
		PmResponse pmResponse = responseEntity.getBody();
		if (pmResponse.getStatus() == 1) {
			return Restful.builder().msg(pmResponse.getMsg()).data(pmResponse.getData()).build();
		} else {
			return Restful.builder().code(Restful.CODE_ERROR).msg(pmResponse.getMsg()).build();
		}
	}

	@Override
	public Restful findDefinitionByType(String typeId) {
		ResponseEntity<PmResponse> response = pmApi.getDefinitionByType(typeId);
		PmResponse body = response.getBody();
		if (Objects.isNull(body) || body.getStatus() != 1) {
			throw new DasException("获取作业流信息失败，原因：" + body.getMsg());
		}
		List<ProcessDefinitionDto> dtos = JSON.parseArray(JSON.toJSONString(body.getData()),
				ProcessDefinitionDto.class);
		Set<TreeViewDto> processChildren = new HashSet<>();
		for (ProcessDefinitionDto dto : dtos) {
			processChildren.add(new TreeViewDto(dto.getId(), dto.getName()));
		}

		return Restful.builder().data(processChildren).build();
	}

}
