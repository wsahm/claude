package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.system.SystemUtil;
import com.sunsheen.jfids.das.spring.common.utils.CmdUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.factory.WebOutputFactory;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.*;
import com.sunsheen.mom.generate.strategy.*;
import com.sunsheen.mom.generate.utils.IamUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wensong
 */
@Service
public class ProjectBackendServiceImpl implements ProjectBackendService {

	private static final Logger logger = LoggerFactory.getLogger(ProjectBackendServiceImpl.class);

	private final GlobalProperties globalProperties;

	private final IamApi iamApi;

	private final GogsProperties gogsProperties;

	private final RepositoryService repositoryService;

	private final JenkinsService jenkinsService;

	private final ApplicationContext applicationContext;

	private final String rootPath;

	private final NotificationService notificationService;

	public ProjectBackendServiceImpl(@Nullable RepositoryService repositoryService, @Nullable GogsProperties gogsProperties,
                                     @Nullable JenkinsService jenkinsService, GlobalProperties globalProperties, IamApi iamApi,
                                     ApplicationContext applicationContext, NotificationService notificationService) {
		this.globalProperties = globalProperties;
		this.repositoryService = repositoryService;
		this.jenkinsService = jenkinsService;
		this.rootPath = globalProperties.getProject().getBackendPath();
		this.applicationContext = applicationContext;
		this.gogsProperties = gogsProperties;
		this.iamApi = iamApi;
		this.notificationService = notificationService;
    }
	@Override
	public Restful findProjectByCode(String projectName) {
		File dotProjectFile = Paths
				.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
		if (dotProjectFile.exists()) {
			BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
			ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
			return Restful.builder().count(1).data(projectListVo).msg("查询工程详情").build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).msg("[projectName]工程不存在").build();
	}

	@Override
	public Restful create(ProjectCreateDto projectCreateDto) {
		// 将工程名加上后缀
		projectCreateDto.setProjectName(StringFactory.getProjectBackendName(projectCreateDto.getProjectName()));
		// 创建后端模式加上前缀
		projectCreateDto.setProjectMode(StringFactory.getProjectBackendMode(projectCreateDto.getProjectMode()));
		// 创建后端工程
		CreateProjectStrategy createProjectStrategy = applicationContext.getBean(projectCreateDto.getProjectMode(), CreateProjectStrategy.class);
		try {
			return createProjectStrategy.createProject(projectCreateDto);
		} catch (RuntimeException e) {
			delete(projectCreateDto.getProjectName(), projectCreateDto.getCreator());
			throw new ProjectException(e.getMessage(), e.fillInStackTrace());
		}
	}

	@Override
	public Restful update(BaseProjectMetadata baseProjectMetadata) {
		String projectName = StringFactory.getProjectBackendName(baseProjectMetadata.getProjectName());
		File projectFile = Paths.get(rootPath, baseProjectMetadata.getProjectName()).toFile();
		if (!projectFile.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		File dotProjectFile = Paths
				.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
				.toFile();
		String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
		ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents, ProjectBaseSourceMetadata.class);
		originProjectBaseSourceMetadata.setUpdateTime(baseProjectMetadata.getUpdateTime());
		originProjectBaseSourceMetadata.setDescription(baseProjectMetadata.getDescription());
		originProjectBaseSourceMetadata.setProjectAsName(baseProjectMetadata.getProjectAsName());
		originProjectBaseSourceMetadata.setIcon(baseProjectMetadata.getIcon());
		originProjectBaseSourceMetadata.setParent(baseProjectMetadata.getParent());
		originProjectBaseSourceMetadata.setUrl(baseProjectMetadata.getUrl());
		originProjectBaseSourceMetadata.setGatewayUrl(baseProjectMetadata.getGatewayUrl());
		originProjectBaseSourceMetadata.setServiceUrl(baseProjectMetadata.getServiceUrl());
		String oldIamUrl = originProjectBaseSourceMetadata.getIamUrl();
		String newIamUrl = baseProjectMetadata.getIamUrl();
		originProjectBaseSourceMetadata.setIamUrl(baseProjectMetadata.getIamUrl());
		ProjectUtil.writeDotProject(rootPath, originProjectBaseSourceMetadata);
		if (StrUtil.isEmpty(oldIamUrl)) {
			oldIamUrl = globalProperties.getIam().getUrl();
		}
		if (!newIamUrl.equals(oldIamUrl)) {
			// IAM地址变更后,需要同步历史权限数据
			syncIam(projectName, oldIamUrl, newIamUrl);
		}
		return Restful.builder().msg("工程目录修改成功").build();
	}


	private void syncIam(String projectName, String oldIamUrl, String newIamUrl) {
		URI oldlUri = URI.create(oldIamUrl);
		URI newUri = URI.create(newIamUrl);
		// 先获取旧数据，避免旧数据不可访问，删除了新数据
		IamTypeDto oldIamTypeDto = iamApi.findTypeByCode(oldlUri, projectName).getBody().getData();
		List<PermissionsDto> permissionsDtos = iamApi.findPermissionByType(oldlUri, oldIamTypeDto.getId()).getBody()
				.getData();
		
		// 先判断新的iam中是否有这个权限类型,有的话就删除
		DasResponse<IamTypeDto> dasResponse = iamApi.findTypeByCode(newUri, projectName).getBody();
		if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
			iamApi.delTypeByCode(newUri, projectName);
		}
		// 拿到最新的权限类型
		IamTypeDto newIamType = iamApi.addType(newUri, oldIamTypeDto).getBody().getData();
		// 将全选数据加入到新的数据库中
		addPermissions(newUri, newIamType, null, permissionsDtos);
	}

	private void addPermissions(URI newUri, IamTypeDto newIamType, PermissionsDto parent,
			List<PermissionsDto> permissionsDtos) {
		if (ObjectUtil.isNotEmpty(parent)) {
			parent.setChildren(null);
		}
		for (PermissionsDto permissionsDto : permissionsDtos) {
			permissionsDto.setParent(parent);
			permissionsDto.setType(newIamType);
			iamApi.addPermissions(newUri, permissionsDto);
			if (CollUtil.isNotEmpty(permissionsDto.getChildren())) {
				addPermissions(newUri, newIamType, permissionsDto, permissionsDto.getChildren());
			}
		}
	}

	@Override
	public Restful delete(String projectName, String creator) {
		File project = Paths.get(globalProperties.getProject().getBackendPath(), projectName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		String nowDateProjectName = projectName + "_"
				+ DateUtil.format(DateUtil.date(), DatePattern.PURE_DATETIME_FORMAT);
		File recycleBin = Paths.get(globalProperties.getProject().getRecycleBin(), nowDateProjectName).toFile();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		// 做逻辑删除,执行挪移操作.
		FileUtil.move(project, recycleBin, true);
		logger.info("工作空间[" + projectName + "]删除成功!");
		try {
			ResponseEntity<DasResponse<IamTypeDto>> dasResponseResponseEntity = iamApi.findTypeByCode(iamUri, projectName);
			DasResponse dasResponse = dasResponseResponseEntity.getBody();
			if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
				iamApi.delTypeByCode(iamUri, projectName);
				logger.info("权限类型[" + projectName + "]删除成功!");
			}
		}catch (Exception e) {
			logger.warn("删除权限类型异常,{}", e.getMessage());
		}
		if (ObjectUtil.isNotEmpty(jenkinsService)) {
			Restful<Boolean> restful = jenkinsService.isJobExist(projectName);
			if (restful.getData()) {
				jenkinsService.delJob(projectName);
				logger.info("Jenkins[" + projectName + "]删除成功!");
			}
		}
		if (ObjectUtil.isNotEmpty(repositoryService)) {
			Restful<Boolean> result = repositoryService.isReposExist(projectName);
			if (result.getData()) {
				repositoryService.delRepos(projectName);
				logger.info("代码仓库[" + projectName + "]删除成功!");
			}
		}
		try {
			notificationService.deleteProject(projectName, creator);
		}catch (Exception e) {
			logger.warn("删除通知异常,{}", e.getMessage());
		}
		return Restful.builder().msg("[" + projectName + "]删除成功!").build();
	}

}
