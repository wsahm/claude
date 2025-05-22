/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.ServiceAssembleDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ServiceAssembleService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */
@Service
public class ServiceAssembleServiceImpl implements ServiceAssembleService {
	private final String rootPath;

	public ServiceAssembleServiceImpl(GlobalProperties globalProperties) {
		this.rootPath = globalProperties.getProject().getRootPath();
	}

	@Override
	public Restful get(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		String unitCode = OmlUtil.findBelong(frontWork, frontName, code);
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, unitCode, code,
				code + Constants.SUFFIX_SA_INFO).toFile();
		if (!file.exists()) {
			return Restful.<PageMetadata.Source>builder().msg("[" + code + "]此服务装配文件不存在").code(Restful.CODE_ERROR)
					.data(null).build();
		}
		ServiceAssembleMetadata metadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		ServiceAssembleMetadata.Source source = metadata.getSource();
		source.setOriginal(Optional.ofNullable(metadata.getSource().getOriginal()).orElse(OriginalEnums.create.name()));
		return Restful.<ServiceAssembleMetadata.Source>builder().msg("页面[" + code + "]读取成功").data(source).build();
	}

	@Override
	public Restful create(AddDto addDto) {
		String projectName = addDto.getProjectName();
		String code = addDto.getCode();
		String name = addDto.getName();
		String sceneUnitCode = addDto.getParentCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		File file = FileUtil.touch(Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,code,
				code + Constants.SUFFIX_SA_INFO).toFile());
		
		BaseMetadata.Meta meta = BeanUtil.copyProperties(addDto, BaseMetadata.Meta.class);
		long dateTime = DateUtil.current();
		meta.setVersion("1.0");
		meta.setCreateTime(dateTime);
		meta.setUpdateTime(dateTime);
		ServiceAssembleMetadata.Reference reference = new ServiceAssembleMetadata.Reference();
		reference.setBelong(addDto.getParentCode());
		ServiceAssembleMetadata metadata = new ServiceAssembleMetadata();
		metadata.setMeta(meta);
		metadata.setReference(reference);
		metadata.setSource(new ServiceAssembleMetadata.Source());
		metadata.getSource().setOriginal(OriginalEnums.create.name());
		FileUtil.writeString(JSON.toJSONString(metadata), file, CharsetUtil.CHARSET_UTF_8);
		// 写入.oml文件
		OmlUtil.add(frontWork, frontName, code, name, addDto.getParentCode());
	
		return Restful.builder().msg("服务装配文件新建[" + name + "]成功").build();
	}

	@Override
	public Restful save(ServiceAssembleDto saveDto) {
		String projectName = saveDto.getProjectName();
		String code = saveDto.getCode();
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		
		ServiceAssembleMetadata.Source source = saveDto.getSource();
		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,code,
				code + Constants.SUFFIX_SA_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此服务装配文件不存在").data(code).build();
		}

		ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		serviceAssembleMetadata.setSource(source);
		long now = System.currentTimeMillis();
		serviceAssembleMetadata.getMeta().setUpdateTime(now);
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(serviceAssembleMetadata), file, CharsetUtil.CHARSET_UTF_8);
		// 更新oml文件中该文件的时间戳
		OmlUtil.updateTimestamp(frontWork, frontName, code, now);
		// TODO 保存文件至后端工程
		return Restful.builder().msg("页面[" + code + "]保存成功").build();
	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,code).toFile();
		// 删文件
		FileUtil.del(file);
		// 删除.oml文件内容
		OmlUtil.delete(frontWork, frontName, code);
		// TODO 删除后端工程中对应文件
		return Restful.builder().msg("服务装配文件[" + code + "]删除成功").build();
	}

	@Override
	public Restful rename(String projectName, String code, String name) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();

		Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,
				code + Constants.SUFFIX_SA_INFO);
		// 更改名字
		ProjectUtil.rename(frontWork, frontName, code, path, name);

		return Restful.builder().msg("页面重命名成功[" + code + "]").build();
	}

}
