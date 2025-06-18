package com.sunsheen.mom.generate.service.impl.project.facotry;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryViewMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryViewDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.vo.FactoryViewVo;
import com.sunsheen.mom.generate.service.FactoryViewService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.tj.client.pojo.dto.CreateScenarioResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.PageDto;
import com.sunsheen.mom.tj.client.pojo.dto.QuerySpecialResultDto;
import com.sunsheen.mom.tj.client.pojo.dto.ScenarioDto;
import com.sunsheen.mom.tj.client.properties.TjProperties;
import com.sunsheen.mom.tj.client.service.TjAppService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 
 * @author ws
 */
@Service
public class FactoryViewServiceImpl implements FactoryViewService {
	private final String rootPath;

	private final TjAppService tjAppService;

	private final TjProperties tjProperties;

	public FactoryViewServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath, TjAppService tjAppService, TjProperties tjProperties) {
		this.rootPath = rootPath;
        this.tjAppService = tjAppService;
        this.tjProperties = tjProperties;
    }

	@Override
	public Restful<FactoryViewVo> get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(PathFactory.getProjectFactoryViewInfoPath(frontWork, frontName, parentCode, code)).toFile();
		if (!file.exists()) {
			return Restful.error("[" + code + "]此工厂视图文件不存在");
		}
		FactoryViewMetadata metadata = FileUtil.readJsonToBean(file, FactoryViewMetadata.class);
		// 调用宁夏应急获取场景信息和页面信息接口
		Restful<?> viewRestful = tjAppService.getScenarioById(metadata.getReference().getViewId());
		if (!viewRestful.isSuccess()) {
			return Restful.error(viewRestful.getMsg());
		}
		Restful<List<PageDto>> pageRestful = tjAppService.queryPage(metadata.getReference().getPageId());
		if (!pageRestful.isSuccess()) {
			return Restful.error(pageRestful.getMsg());
		}
		FactoryViewVo vo = FactoryViewVo.builder().scenario(viewRestful.getData()).page(pageRestful.getData()).build();
		return Restful.okWithData(vo);
	}

	@Override
	public Restful create(AddDto addDto) {
		// 通过项目所属的专题code找到其id
		Restful<QuerySpecialResultDto> specialResult = tjAppService.querySpecialByCode(tjProperties.getSpecial());
		if (!specialResult.isSuccess()) {
			return specialResult;
		}
		// 调用宁夏应急创建场景接口
		ScenarioDto dto = ScenarioDto.builder().service_name(addDto.getName())
				.app_id(specialResult.getData().getApp_id()).build();
		Restful<CreateScenarioResultDto> scenarioResult = tjAppService.createScenario(dto);
		if (!scenarioResult.isSuccess()) {
			return scenarioResult;
		}

		String frontWork = PathFactory.getProjectWorkPath(rootPath, addDto.getProjectName());
		String frontName = StringFactory.getProjectFrontName(addDto.getProjectName());

		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY,
				ProjectConstants.FACTORY_DIR, addDto.getParentCode(), addDto.getCode() + Constants.SUFFIX_PRO_FAC_VIEW_INFO).toFile());
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		FactoryViewMetadata.Reference reference = new FactoryViewMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		reference.setViewId(scenarioResult.getData().getScenarioId());
		reference.setPageId(scenarioResult.getData().getPageId());
		FactoryViewMetadata metadata = new FactoryViewMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new FactoryViewMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, addDto.getCode(), addDto.getName(), addDto.getParentCode());

		return Restful.builder().msg("工厂视图文件新建[" + addDto.getName() + "]成功").build();
	}

	@Override
	public Restful save(FactoryViewDto saveDto) {
		String projectName = saveDto.getProjectName();
		String code = saveDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_VIEW_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此工厂视图文件不存在").code(Restful.CODE_ERROR).data(code).build();
		}
		FactoryViewMetadata metadata = FileUtil.readJsonToBean(file, FactoryViewMetadata.class);

		// 组装修改的参数
		PageDto pageDto = new PageDto();
		pageDto.setApp_service_id(metadata.getReference().getViewId());
		pageDto.setPage_id(metadata.getReference().getPageId());
		pageDto.setPage_name(saveDto.getPage().getPageName());
		PageDto.PageContent pageContent = new PageDto.PageContent();
		pageContent.setPage_config(saveDto.getPage().getPageConfig());
		pageContent.setPage_id(pageDto.getPage_id());
		pageDto.setPage_content(pageContent);
		// 调用宁夏应急修改页面接口
		Restful<String> restful = tjAppService.updatePage(pageDto);
		if (!restful.isSuccess()) {
			return restful;
		}
		return Restful.builder().msg("工厂视图[" + code + "]保存成功").build();
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_VIEW_INFO).toFile();
		FactoryViewMetadata metadata = FileUtil.readJsonToBean(file, FactoryViewMetadata.class);
		// 删除宁夏应急删除场景
		tjAppService.deleteScenarioById(metadata.getReference().getViewId());
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		OmlUtil.delete(frontWork, frontName, code);
		return Restful.builder().msg("工厂视图[" + code + "]删除成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		String parentCode = OmlUtil.findBelong(frontWork, frontName, code);
		Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FACTORY, ProjectConstants.FACTORY_DIR,
				parentCode, code + Constants.SUFFIX_PRO_FAC_VIEW_INFO);
		FactoryViewMetadata metadata = FileUtil.readJsonToBean(path, FactoryViewMetadata.class);
		// 宁夏应急修改场景名称
		tjAppService.renameScenario(metadata.getReference().getViewId(), name);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);

		return Restful.builder().msg("工厂视图重命名成功[" + code + "]").build();
	}

}
