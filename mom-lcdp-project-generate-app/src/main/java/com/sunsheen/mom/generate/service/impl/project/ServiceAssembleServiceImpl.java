/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata.Maven;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.ServiceAssembleDto;
import com.sunsheen.mom.generate.pojo.enums.OriginalEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ServiceAssembleService;
import com.sunsheen.mom.generate.utils.MavenUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */
@Service
public class ServiceAssembleServiceImpl implements ServiceAssembleService {
	private final String rootPath;
	private final String backendPath;

	private final RepositoryCodeService repositoryCodeService;

	public ServiceAssembleServiceImpl(GlobalProperties globalProperties, RepositoryCodeService repositoryCodeService) {
		this.rootPath = globalProperties.getProject().getRootPath();
		this.repositoryCodeService = repositoryCodeService;
		this.backendPath = globalProperties.getProject().getBackendPath();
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
		
		File file = FileUtil.touch(Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,
				code, code + Constants.SUFFIX_SA_INFO).toFile());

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
	
		OmlUtil.add(rootPath, projectName, code, name, addDto.getParentCode());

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
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode, code,
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,code,
				code + Constants.SUFFIX_SA_INFO).toFile();
		if (!file.exists()) {
			return Restful.builder().msg("[" + code + "]此服务装配文件不存在").code(Restful.CODE_ERROR).data(code).build();
		}
		String content = saveDto.getSource().getContent();
		String className = saveDto.getSource().getClassName();
		if (StrUtil.isEmpty(content) || StrUtil.isEmpty(className)) {
			return Restful.builder().msg("缺少参数").code(Restful.CODE_ERROR).data(code).build();
		}

		ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		List<Maven> oldDependencies = Optional.ofNullable(serviceAssembleMetadata.getSource())
				.orElse(new ServiceAssembleMetadata.Source()).getDependencies();
		serviceAssembleMetadata.setSource(source);
		long now = System.currentTimeMillis();
		serviceAssembleMetadata.getMeta().setUpdateTime(now);
		// 写入文件
		FileUtil.writeString(JSON.toJSONString(serviceAssembleMetadata), file, CharsetUtil.CHARSET_UTF_8);
		// 更新oml文件中该文件的时间戳
		OmlUtil.updateTimestamp(frontWork, frontName, code, now);
		// TODO 保存文件至后端工程
		return Restful.builder().msg("页面[" + code + "]保存成功").build();
		OmlUtil.updateTimestamp(rootPath, projectName, code, now);
		// 保存文件至后端工程
		updJavaFile(projectName, className, content);
		updPomFile(saveDto.getSource().getDependencies(), oldDependencies, projectName);
		pushBackendProject(projectName, "服务装配代码推送");

		return Restful.builder().msg("服务装配[" + code + "]保存成功").build();
	}

	// TODO 抽取为公共部分
	private void pushBackendProject(String projectName, String msg) {
		String actualProjectName = projectName + "-backend";
		Restful<?> pullRestful = repositoryCodeService.pull(Paths.get(backendPath, actualProjectName).toString(),
				actualProjectName);
		if (Restful.CODE_OK != pullRestful.getCode()) {
			throw new BusinessException(pullRestful.getMsg());
		}
		Restful<Commit> restful = repositoryCodeService.push(Paths.get(backendPath, actualProjectName).toString(), "",
				msg);
		if (restful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(restful.getMsg());
		}
	}

	/**
	 * @param dependencies
	 * @param projectName
	 */
	private void updPomFile(List<Maven> dependencies, List<Maven> oldDependencies, String projectName) {
		String pomPath = PathFactory.getProjectBackendPomFile(backendPath, projectName);
		File pomFile = new File(pomPath);
		if (!pomFile.exists()) {
			throw new RuntimeException("pom文件不存在");
		}
		removeDenpendencies(pomFile, oldDependencies);
		addDependencies(pomFile, dependencies);

	}

	/**
	 * @param pomFile
	 * @param dependencies
	 */
	private void addDependencies(File pomFile, List<Maven> dependencies) {
		for (Maven maven : dependencies) {
			String groupId = maven.getGroupId();
			String artifactId = maven.getArtifactId();
			String version = maven.getVersion();
			if (MavenUtil.hasCoordinate(pomFile, groupId, artifactId, version)) {
				continue;
			}
			String dependencyStr = "<dependency>\n" + "	<groupId>" + groupId + "</groupId>\n" + "	<artifactId>"
					+ artifactId + "</artifactId>\n" + "	<version>" + version + "</version>\n" + "</dependency>";
			String pomStr = FileUtil.readString(pomFile);
			pomStr = pomStr.replace("<dependencies>", "<dependencies>\n" + dependencyStr);
			FileUtil.writeString(pomStr, pomFile);
		}

	}

	private static void removeDenpendencies(File pomFile, List<Maven> depencies) {
		if (CollUtil.isEmpty(depencies)) {
			return;
		}
		try {
			Document doc = XmlUtil.readXML(pomFile);
			Element docuElement = doc.getDocumentElement();
			// 2. 获取dependencies元素及其所有dependency子元素
			Element dependenciesElement = XmlUtil.getElement(docuElement, "dependencies");
			if (dependenciesElement == null) {
				return; // 如果没有dependencies节点，直接返回
			}
			List<Element> dependencyElements = XmlUtil.getElements(dependenciesElement, "dependency");
			for (Maven maven : depencies) {
				String groupId = maven.getGroupId();
				String artifactId = maven.getArtifactId();
				String version = maven.getVersion();
				Element removeElement = MavenUtil.findMatchingDependency(docuElement, dependencyElements, groupId,
						artifactId, version);
				if (removeElement != null) {
					dependenciesElement.removeChild(removeElement);
				}
			}
			MavenUtil.writeDocumentToFile(doc, pomFile);
		} catch (Exception e) {
			throw new RuntimeException("解析 pom.xml 失败", e);
		}
	}

	/**
	 * @param projectName
	 * @param className
	 */
	private void updJavaFile(String projectName, String className, String content) {
		String packageName = "com.sunsheen." + projectName + ".component." + className;
		content = content.replace("${packageName}", packageName).replace("${projectName}", packageName);
		FileUtil.writeString(content, PathFactory.getProjectBackendCodeFilePath(backendPath, projectName, className));

	}

	@Override
	public Restful delete(String projectName, String code) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		OmlMetadata metadata = OmlUtil.readOml(frontWork, frontName);
		String sceneUnitCode = metadata.getReference().get(code).getBelong();
		File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode,code).toFile();
		File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_UNIT, sceneUnitCode, code,
				code + Constants.SUFFIX_SA_INFO).toFile();
		ServiceAssembleMetadata serviceAssembleMetadata = FileUtil.readJsonToBean(file, ServiceAssembleMetadata.class);
		// 删文件
		FileUtil.del(file.getParent());
		// 删除.oml文件内容
		OmlUtil.delete(frontWork, frontName, code);
		// TODO 删除后端工程中对应文件
		OmlUtil.delete(rootPath, projectName, code);
		// 删除后端工程中对应文件
		String className = serviceAssembleMetadata.getSource().getClassName();
		if (StrUtil.isNotEmpty(className)) {
			FileUtil.del(PathFactory.getProjectBackendCodeFilePath(backendPath, projectName, className));
			pushBackendProject(projectName, "服务装配文件删除");
		}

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
