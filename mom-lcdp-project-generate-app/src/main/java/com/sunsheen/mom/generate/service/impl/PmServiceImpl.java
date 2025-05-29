package com.sunsheen.mom.generate.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.service.PmService;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;

@Service
public class PmServiceImpl implements PmService {

	private final PmApi pmApi;

	private final TemplateStrategy templateStrategy;

	private final String rootPath;

	public PmServiceImpl(@Nullable PmApi pmApi,
			@Qualifier(ProjectConstants.DEFAULT_CREATE_DEFINITION_JSON) TemplateStrategy templateStrategy,
			@Qualifier(ProjectConstants.ROOT_PATH) String rootPath) {
		this.pmApi = pmApi;
		this.templateStrategy = templateStrategy;
		this.rootPath = rootPath;
	}

	@Override
	public Restful createDefinition(DefinitionDto definitionDto) {
		String uniqueKey = "newProcess_" + System.currentTimeMillis();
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
		List<ProcessDefinitionDto> dtos = findDefinitionsByType(typeId);

		return Restful.builder().data(dtos).count(dtos.size()).build();
	}

	@Override
	public Restful findDefinition(String projectName, String unitCode) {
		if (StrUtil.isNotEmpty(unitCode)) {
			return findDefinitionByType(unitCode);
		}
		if (StrUtil.isEmptyIfStr(projectName)) {
			return Restful.error("未传递参数");
		}
		List<ProcessDefinitionDto> res = new ArrayList<>();
		String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		Map<String, OmlMetadata.Reference> referenceMap =  OmlUtil.findReferenceMapStartsWith(workPath, frontName, Constants.SCENE_UNIT_CODE_PREFIX_DY);
		for (String key: referenceMap.keySet()) {
			res.addAll(findDefinitionsByType(key));
		}
		return Restful.builder().data(res).count(res.size()).build();
	}

	
	private List<ProcessDefinitionDto> findDefinitionsByType(String type) {
		ResponseEntity<PmResponse> response = pmApi.getDefinitionByType(type);
		PmResponse body = response.getBody();
		if (Objects.isNull(body) || body.getStatus() != 1) {
			throw new DasException("获取作业流信息失败，原因：" + body.getMsg());
		}
		List<ProcessDefinitionDto> dtos = JSON.parseArray(JSON.toJSONString(body.getData()),
				ProcessDefinitionDto.class);

		for (ProcessDefinitionDto dto : dtos) {
			dto.setContent(null);
		}
		return dtos;
	}
}
