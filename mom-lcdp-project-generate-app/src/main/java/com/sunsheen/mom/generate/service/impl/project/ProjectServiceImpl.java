package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.sunsheen.mom.common.exception.DasException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.pojo.Node;
import com.sunsheen.jfids.das.spring.common.utils.CmdUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.ProjectException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.common.pojo.dto.das.ResultDto;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import com.sunsheen.mom.devops.pojo.enums.JenkinsBuildStatusEnums;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.api.MomrcApi;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.factory.WebOutputFactory;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcSceneDto;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfigCommon;
import com.sunsheen.mom.generate.pojo.dto.project.PublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;
import com.sunsheen.mom.generate.pojo.enums.DBTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.pojo.enums.ServiceVersionEnums;
import com.sunsheen.mom.generate.pojo.enums.web.DisplayEnums;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata.Reference;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.pojo.vo.ManageNodeVo;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.pojo.vo.ProjectPublishStatusVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.FactoryCreateStrategy;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.strategy.ViewStrategy;
import com.sunsheen.mom.generate.strategy.WebStrtegy;
import com.sunsheen.mom.generate.utils.IamUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.generate.utils.YmlUtil;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.setting.yaml.YamlUtil;
import cn.hutool.system.SystemUtil;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectServiceImpl
 */
@Service
public class ProjectServiceImpl implements ProjectService {

	private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);

	private final GlobalProperties globalProperties;

	private final IamApi iamApi;

	private final GogsProperties gogsProperties;

	private final RepositoryService repositoryService;

	private final JenkinsService jenkinsService;

	private final ApplicationContext applicationContext;

	private final String rootPath;

	private final NotificationService notificationService;

	private final BaseSourceApi baseSourceApi;

	private final String backendPath;

	private final RepositoryCodeService repositoryCodeService;
	
	private final VcsCodeService vcsCodeService;

	private final RegistryApi registryApi;

	private final MomrcApi momrcApi;
	private final DevopsService devopsService;
	/**
	 * 获取项目发布状态前置等待时间
	 */
	@Value("${mom.wait-time:2}")
	private Long waitTime;

	public ProjectServiceImpl(@Nullable RepositoryService repositoryService, @Nullable GogsProperties gogsProperties,
							  @Nullable JenkinsService jenkinsService, GlobalProperties globalProperties, IamApi iamApi,
							  ApplicationContext applicationContext, NotificationService notificationService, BaseSourceApi baseSourceApi,
							  RepositoryCodeService repositoryCodeService, VcsCodeService vcsCodeService, RegistryApi registryApi, MomrcApi momrcApi, DevopsService devopsService) {
		this.globalProperties = globalProperties;
		this.repositoryService = repositoryService;
		this.jenkinsService = jenkinsService;
		this.rootPath = globalProperties.getProject().getRootPath();
		this.applicationContext = applicationContext;
		this.gogsProperties = gogsProperties;
		this.iamApi = iamApi;
		this.notificationService = notificationService;
		this.baseSourceApi = baseSourceApi;
		this.backendPath = globalProperties.getProject().getBackendPath();
		this.repositoryCodeService = repositoryCodeService;
		this.vcsCodeService = vcsCodeService;
		this.registryApi = registryApi;
		this.momrcApi = momrcApi;
		this.devopsService = devopsService;
	}

	@Override
	public Restful list(PageProjectDto pageProjectDto) {
		String viewType = "description";
		String view = pageProjectDto.getView();
		if (StrUtil.isNotEmpty(view)) {
			viewType = pageProjectDto.getView();
		}
		ProjectListStrategy projectListStrategy = applicationContext.getBean(viewType, ProjectListStrategy.class);
		return projectListStrategy.list(pageProjectDto);
	}

	@Override
	public Restful findProjectByCode(String projectName) {
		File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT).toFile();
		if (dotProjectFile.exists()) {
			BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile, BaseProjectMetadata.class);
			ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
			return Restful.builder().count(1).data(projectListVo).msg("查询工程详情").build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).msg("[projectName]工程不存在").build();
	}

	@Override
	public Restful create(ProjectCreateDto projectCreateDto) {
		if (StrUtil.isBlank(projectCreateDto.getLowCodePlatformVersion())) {
			projectCreateDto.setLowCodePlatformVersion("0.4");
		}

		CreateProjectStrategy createProjectStrategy = applicationContext.getBean(projectCreateDto.getProjectMode(),
				CreateProjectStrategy.class);
		try {
			Restful restful = createProjectStrategy.createProject(projectCreateDto);
			if (restful.getCode() == Restful.CODE_ERROR) {
				return restful;
			}
			// 创建工程成功后，创建工程对应的后端工程
			createProjectStrategy = applicationContext.getBean(
					StringFactory.getProjectBackendMode(projectCreateDto.getProjectMode()),
					CreateProjectStrategy.class);
			Restful createBackEndResult = createProjectStrategy.createProject(projectCreateDto);
			if (createBackEndResult.getCode() == Restful.CODE_ERROR) {
				delete(projectCreateDto.getProjectName(), projectCreateDto.getCreator());
			}

			// 在iam中创建对应的权限
			IamUtil.addProjectIamPermission(globalProperties, iamApi, projectCreateDto.getProjectName(), projectCreateDto.getProjectName());
			return createBackEndResult;
		} catch (RuntimeException e) {
			logger.error("创建工程失败", e);
			delete(projectCreateDto.getProjectName(), projectCreateDto.getCreator());
			throw new ProjectException(e.getMessage(), e.fillInStackTrace());
		}
	}

	@Override
	public Restful update(BaseProjectMetadata baseProjectMetadata) {
		String projectName = baseProjectMetadata.getProjectName();
		File projectFile = Paths.get(rootPath, baseProjectMetadata.getProjectName()).toFile();
		if (!projectFile.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		File dotProjectFile = Paths.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_PROJECT).toFile();
		String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
		ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents,
				ProjectBaseSourceMetadata.class);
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
		if (StrUtil.isBlank(newIamUrl)) {
			newIamUrl = globalProperties.getIam().getUrl();
		}
		originProjectBaseSourceMetadata.setIamUrl(newIamUrl);
		ProjectUtil.writeDotProject(rootPath, originProjectBaseSourceMetadata, projectName);
//		if (StrUtil.isEmpty(oldIamUrl)) {
//			oldIamUrl = globalProperties.getIam().getUrl();
//		}
//		if (!newIamUrl.equals(oldIamUrl)) {
//			// IAM地址变更后,需要同步历史权限数据
//			syncIam(projectName, oldIamUrl, newIamUrl);
//		}
		URI iamUri = IamUtil.getIamUri(globalProperties, projectName);
		DasResponse<PermissionsDto> response = iamApi.findPermissionByCode(iamUri, projectName, globalProperties.getIam().getProjectPermissionTypeCode()).getBody();
		if (Objects.isNull(response) || !response.getCode().equals(0)) {
			throw new DasException("获取权限信息失败，请检查IAM系统");
		}
		PermissionsDto permissionsDto = response.getData();
		permissionsDto.setName(baseProjectMetadata.getProjectAsName());
		permissionsDto.setDescription(baseProjectMetadata.getDescription());
		iamApi.updPermission(iamUri, permissionsDto);

		return Restful.builder().msg("工程目录修改成功").build();
	}

	@Override
	public Restful build(String projectName, String type) {
		String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		if (StrUtil.isEmpty(type)) {
			OmlUtil.buildOml(applicationContext, frontWork, frontName);
		} else {
			OmlUtil.updateOml(applicationContext, frontWork, frontName, type);
		}

		return Restful.builder().msg("工程编译成功").build();
	}

	@Override
	public Restful<?> publish(PublishDto publishDto) {
		String type = publishDto.getType();
		String projectName = publishDto.getProjectName();
		if (type.equals(DeployEnums.BACKEND.getCode()) || type.equals(DeployEnums.ALL.getCode())) {
			String backendName = StringFactory.getProjectBackendName(projectName);
			jenkinsService.buildJob(backendName, new HashMap<>());
//			vcsCodeService.push(projectName, type);
		}
		return Restful.builder().build();
	}

	@Override
	public SseEmitter getJobConsoleText(String projectName) {
		return devopsService.getJobConsole(projectName);
	}

	@Override
	public Restful findProjectByNames(List<String> projectNames) {
		List<ProjectListVo> vos = new ArrayList<>();
		for (String projectName : projectNames) {
			File dotProjectFile = Paths.get(rootPath, projectName, ProjectConstants.DOT_PROJECT).toFile();
			if (dotProjectFile.exists()) {
				BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile,
						BaseProjectMetadata.class);
				ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
				vos.add(projectListVo);
			}
		}
		return Restful.okWithData(vos);
	}

	@Override
	public Restful<List<QueryRefInfoVo>> getMaterialTree(List<QueryRefInfoDto> queryRefInfoDtos) {
		// 按照项目分组
		Map<String, List<QueryRefInfoDto>> projectGroup = queryRefInfoDtos.stream().collect(Collectors.groupingBy(QueryRefInfoDto::getProjectName));
		// 每个项目分开处理
		List<QueryRefInfoVo> vos = new ArrayList<>();
		projectGroup.forEach((projectName, queryRefInfoDtoList) -> {
			// 读取项目的.project文件
			String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
			String frontName = StringFactory.getProjectFrontName(projectName);
			File dotProjectFile = Paths.get(workPath, ProjectConstants.DOT_PROJECT).toFile();
			if (!dotProjectFile.exists()) {
				return;
			}
			BaseProjectMetadata projectBaseSource = FileUtil.readJsonToBean(dotProjectFile,
					BaseProjectMetadata.class);
			// 读取项目的oml文件
			OmlMetadata omlMetadata = OmlUtil.readOml(workPath, frontName);
			QueryRefInfoVo vo = new QueryRefInfoVo();
			vo.setProjectName(projectName);
			vo.setCode(projectName);
			vo.setName(projectBaseSource.getProjectAsName());
			vo.setCodePath(projectName);
			vo.setNamePath(projectBaseSource.getProjectAsName());
			// 记录路径
			StringBuilder codePath = new StringBuilder(projectName);
			StringBuilder namePath = new StringBuilder(projectBaseSource.getProjectAsName());
			// 获取code与对象的映射
			Map<String, QueryRefInfoDto> map = queryRefInfoDtoList.stream().collect(Collectors.toMap(
					(item) -> item.getProjectName() + "-" + item.getCode(),
					Function.identity(),
					(first, second) -> first));
			vo.setChild(getMaterialTree(map, ProjectConstants.FACTORY_OPERATIONS, projectName, codePath, namePath, omlMetadata));
			vos.add(vo);
		});
		return Restful.okWithData(vos);
	}

	/**
	 *
	 * @param map
	 * @param parent
	 * @param projectName
	 * @param codePath
	 * @param namePath
	 * @param metadata
	 * @return
	 */
	private List<QueryRefInfoVo> getMaterialTree(Map<String, QueryRefInfoDto> map, String parent, String projectName,
												 StringBuilder codePath, StringBuilder namePath, OmlMetadata metadata) {
		List<String> child = OmlUtil.findChild(metadata.getReference(), parent);
		List<QueryRefInfoVo> vos = new ArrayList<>();
		for (String code : child) {
			Reference reference = metadata.getReference().get(code);
			StringBuilder copyCodePath = new StringBuilder(codePath + "=>" + code);
			StringBuilder copyNamePath = new StringBuilder(namePath + "=>" + reference.getName());
			// 创建vo
			QueryRefInfoVo vo = new QueryRefInfoVo();
			vo.setProjectName(projectName);
			vo.setCodePath(copyCodePath.toString());
			vo.setNamePath(copyNamePath.toString());
			vo.setName(reference.getName());
			vo.setCode(code);
			// 获取子级
			vo.setChild(getMaterialTree(map, code, projectName, copyCodePath, copyNamePath, metadata));
			// 如果该code在map中或者存在子级则添加到vos中
			if (map.containsKey(projectName + "-" + code) || !vo.getChild().isEmpty()) {
				vos.add(vo);
			}
		}
		return vos;
	}

	@Override
	public Restful history() {
		if (ObjectUtil.isEmpty(gogsProperties)) {
			return Restful.builder().data(new ArrayList<>()).msg("未关联GIT仓库,无法获取历史项目").build();
		}
		String userName = gogsProperties.getUsername();
		List<BaseProjectMetadata> workspaces = ProjectUtil.getWorkspaceProject(rootPath);
		List<ProjectListVo> projectListVos = BeanUtil.copyToList(workspaces, ProjectListVo.class);
		Restful<List<ReposDto>> restful = repositoryService.getAllRepos();
		List<ReposDto> repos = restful.getData();
		for (ReposDto repo : repos) {
			ReposDto.Owner owner = repo.getOwner();
			if (!userName.equals(owner.getUsername())) {
				continue;
			}
			ProjectListVo plv = new ProjectListVo();
			plv.setProjectName(repo.getName());
			plv.setProjectAsName(repo.getDescription());
			plv.setCreateTime(DateUtil.parse(repo.getCreatedAt().toString()).getTime());
			plv.setUpdateTime(DateUtil.parse(repo.getUpdatedAt().toString()).getTime());
			plv.setIcon("");
			plv.setSourceType(ProjectListVo.SOURCE_TYPE_GOGS);
			if (!projectListVos.contains(plv)) {
				projectListVos.add(plv);
			}
		}
		return Restful.builder().msg("获取历史工程成功").data(projectListVos).count(projectListVos.size()).build();
	}

	@Override
	public Restful compile(String projectName) {
		deleteOldResource(projectName);
		// 组装出码json
		Map<String, Object> result = assembleCompileJson(projectName);
		Restful<String> compileRestful = executeComplie(projectName, result.get("data").toString());
		if (compileRestful.getCode() == Restful.CODE_ERROR) {
			return compileRestful;
		}
		String dstPath = compileRestful.getData();
		// 出码后置操作
		compileAfter(projectName, dstPath, (MultiValueMap<String, String>) result.get("pagePath"));
		addPublic(projectName);
		// 将src/main/biz/image下文件放到classpath:image下
		moveImage(projectName,
				Paths.get(ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.PROJECT_IMAGE_BUCKET).toString());
		addSrc(projectName);
		addPm(projectName);
		return Restful.builder().msg("工程出码成功").build();
	}

	@Override
	public Restful<?> initNavigation(String projectName) {
		File projectFile = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName)).toFile();
		if (!projectFile.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		File dotProjectFile = Paths
				.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT)
				.toFile();
		String contents = FileUtil.readString(dotProjectFile, CharsetUtil.CHARSET_UTF_8);
		ProjectBaseSourceMetadata originProjectBaseSourceMetadata = JSONUtil.toBean(contents,
				ProjectBaseSourceMetadata.class);
		String iamUrl = ObjectUtil.defaultIfBlank(originProjectBaseSourceMetadata.getIamUrl(),
				globalProperties.getIam().getUrl());
		syncIam(originProjectBaseSourceMetadata, iamUrl);

		return Restful.builder().build();
	}

	@Override
	public Restful<?> saveDbConfigCommon(String projectName, List<DbConfigCommon> configList) {
		if (Objects.isNull(configList) || configList.isEmpty()) {
			return Restful.error("数据源信息不能为空", "");
		}
		// 校验工程是否存在
		String projectWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		if (!FileUtil.exist(projectWork)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		// 获取后端配置信息
		String ymlPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
		if (!FileUtil.exist(ymlPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程配置文件缺失").build();
		}
		// 先pull代码，如果存在冲突则本地强制覆盖远程
		Restful pullRestful = repositoryCodeService.pull(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectBackendName(projectName));
		if (Restful.CODE_OK != pullRestful.getCode()) {
			return pullRestful;
		}
		Dict dict = YamlUtil.loadByPath(ymlPath);
		Map<String, Object> database = (Map) ((Map) dict.get("hearken")).get("database");
		// 只保留default配置
		for (String key : database.keySet()) {
			if ("default".equals(key)) {
				continue;
			}
			database.remove(key);
		}
		// 设置上传的值
		for (DbConfigCommon config : configList) {
			database.put("driver-class-name", config.getDriverClassName());
			database.put("url", config.getUrl());
			database.put("username", config.getUsername());
			database.put("password", config.getPassword());
			database.put("dialect", config.getDialect());
		}

		try {
			YamlUtil.dump(dict, new FileWriter(ymlPath));
			// 推送最新代码
			Restful<Commit> restful = repositoryCodeService
					.commitAndPush(PathFactory.getProjectBackendWork(rootPath, projectName), "", "更新数据源信息");
			if (restful.getCode() == Restful.CODE_ERROR) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]推送配置文件失败").build();
			}
		} catch (IOException e) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]配置文件保存失败").build();
		}
		return Restful.ok("[" + projectName + "]数据源保存成功");
	}

	@Override
	public Restful<?> saveDbConfig(String projectName, List<DbConfig> configList) {
		if (Objects.isNull(configList) || configList.isEmpty()) {
			return Restful.error("数据源信息不能为空", "");
		}
		// 校验工程是否存在
		String projectWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		if (!FileUtil.exist(projectWork)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程不存在").build();
		}
		// 获取后端配置信息
		String ymlPath = PathFactory.getProjectBackendConfigPath(rootPath, projectName);
		if (!FileUtil.exist(ymlPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]工程配置文件缺失").build();
		}
		// 先pull代码，如果存在冲突则本地强制覆盖远程
		Restful pullRestful = repositoryCodeService.pull(PathFactory.getProjectBackendWork(rootPath, projectName),
				projectName + "-backend");
		if (Restful.CODE_OK != pullRestful.getCode()) {
			return pullRestful;
		}
		Dict dict = YamlUtil.loadByPath(ymlPath);
		// 删除数据源信息留下默认的
		for (ServiceVersionEnums version : ServiceVersionEnums.values()) {
			Map<String, Object> map = YmlUtil.getYmlConfigByParamsPath(dict, version.getYmlConfigPath());
			List<String> keysToRemove = new ArrayList<>();
			// 删除除了默认配置的数据源信息
			for (String key : map.keySet()) {
				Map<String, Object> child = (Map<String, Object>) map.get(key);
				// 判断其是否为数据源信息
				if (child.isEmpty() || Objects.isNull(child.get("driver-class-name"))) {
					continue;
				}
				// 判断其是否为默认数据源信息，如果是则跳过
				if (version.getDefaultConfigName().equals(key)) {
					continue;
				}
				keysToRemove.add(key);
			}
			for (String key : keysToRemove) {
				map.remove(key);
			}
		}
		// 在项目的描述文件中找到使用低代码平台的版本
		ServiceVersionEnums serviceVersion = ProjectUtil.getProjectServiceVersion(rootPath, projectName);

		for (DbConfig config : configList) {
			// 获取到不同版本需要填写数据库连接信息的路径
			String[] dbs = config.getDbName().split(" ");
			for (String db : dbs) {
				Map<String, Object> database = YmlUtil.getYmlConfigByParamsPath(dict, serviceVersion.getYmlConfigPath() + '.'
						+ StringFactory.getProjectDataSourceName(config.getDataName(), db));
				DBTypeEnums dbType = config.getType();
				database.put("driver-class-name", dbType.getDriverClassName());
				database.put("url", String.format(dbType.getUrl(), config.getHost(), config.getPort(), db));
				database.put("username", config.getUsername());
				database.put("password", config.getPassword());
				database.put("dialect", dbType.getDialect());
			}
		}
		try {
			YamlUtil.dump(dict, new FileWriter(ymlPath));
			// 推送最新代码
			Restful<Commit> restful = repositoryCodeService
					.commitAndPush(PathFactory.getProjectBackendWork(rootPath, projectName), "", "更新数据源信息");
			if (restful.getCode() == Restful.CODE_ERROR) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]推送配置文件失败").build();
			}
		} catch (IOException e) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]配置文件保存失败").build();
		}
		return Restful.ok("[" + projectName + "]数据源保存成功");
	}

	@Override
	public Restful<?> getProjectPublishStatus(String projectName) {
		// 先查询Jenkins构建状态
		Restful<JenkinsLastBuildDto> restful = jenkinsService.getLastBuild(projectName);
		ProjectPublishStatusVo.ProjectPublishStatusVoBuilder builder = ProjectPublishStatusVo.builder();
		if (restful.getCode() == Restful.CODE_ERROR) {
			return Restful.error("[" + projectName + "]查询Jenkins构建状态失败", builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		// 拿到返回值中的第一个就是最近的构建
		if (Objects.isNull(restful.getData())) {
			return Restful.error("[" + projectName + "]没有构建", builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		JenkinsLastBuildDto jenkinsLastBuildDto = restful.getData();
		// 判断其状态
		if (JenkinsBuildStatusEnums.AWAIT.getStatus().equals(jenkinsLastBuildDto.getResult())) {
			return Restful.error(restful.getMsg(), builder.status(jenkinsLastBuildDto.getResult()).progress(5).build());
		}
		if (StrUtil.isEmpty(jenkinsLastBuildDto.getResult()) && jenkinsLastBuildDto.getStatus()) {
			int progress =  calBuildProgress(jenkinsLastBuildDto);
			return Restful.error("[" + projectName + "]构建中", builder.status(JenkinsBuildStatusEnums.BUILD.getStatus()).progress(progress).build());
		}
		if (jenkinsLastBuildDto.getStatus()) {
			int progress =  calBuildProgress(jenkinsLastBuildDto);
			return Restful.error("[" + projectName + "]构建后置处理中", builder.status(JenkinsBuildStatusEnums.BUILD.getStatus()).progress(progress).build());
		}
		// 如果状态不是成功则直接返回
		if (!JenkinsBuildStatusEnums.SUCCESS.getStatus().equals(jenkinsLastBuildDto.getResult())) {
			return Restful.error("[" + projectName + "]构建为不通过，状态为：[" + jenkinsLastBuildDto.getResult() + "]",
					builder.status(jenkinsLastBuildDto.getResult()).progress(0).build());
		}
		// 如果是构建成功则去管控中心查看其运行的状态
		ResponseEntity<EntityDto> response = registryApi.searchApp(projectName);
		if (!response.getStatusCode().equals(HttpStatus.OK)) {
			return Restful.error("[" + projectName + "]查询管控中心状态失败", builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		if (Objects.isNull(response.getBody()) || !response.getBody().getStatus()) {
			return Restful.error("[" + projectName + "]查询管控中心状态失败", builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		List<Node> data = JSON.parseArray(JSON.toJSONString(response.getBody().getData()), Node.class);
		if (data.isEmpty()) {
			return Restful.error("管控中心中没有[" + projectName + "]", builder.status(JenkinsBuildStatusEnums.UNKNOWN.getStatus()).build());
		}
		// 取第一条
		Node node = data.getFirst();
		// 判断其状态
		if (!node.getStatus().equals(Node.STATUS_RUNNING)) {
			return Restful.error("管控中心中[" + projectName + "]状态为：[" + node.getStatus() + "]", builder.status(node.getStatus()).progress(90).build());
		}
		return Restful.ok("应用已发布", builder.progress(100).build());
	}

	/**
	 * 估算构建进度
	 * @param jenkinsLastBuildDto
	 * @return
	 */
	private int calBuildProgress(JenkinsLastBuildDto jenkinsLastBuildDto) {
		// 计算构建进度
		long estimatedDuration = jenkinsLastBuildDto.getEstimatedDuration();
		// 构建运行时间
		long duration = System.currentTimeMillis() - jenkinsLastBuildDto.getTimestamp();
		if (jenkinsLastBuildDto.getTimestamp().equals(0L)) {
			duration = 0L;
		}
		return Math.min((int) (duration * 75 / estimatedDuration), 75) + 5;
	}

	@Override
	public SseEmitter getProjectPublishStatusStream(String projectName) throws InterruptedException {
		Thread.sleep(waitTime * 1000L);
		SseEmitter sseEmitter = new SseEmitter(-1L);
		ExecutorService executorService = Executors.newSingleThreadExecutor();
		RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
		executorService.execute(() -> {
			try {
				RequestContextHolder.setRequestAttributes(requestAttributes);
				int unknownCount = 0;
				while (true) {
					Thread.sleep(1000L);
					Restful<?> restful = this.getProjectPublishStatus(StringFactory.getProjectDevopsName(projectName));
					// 返回为 ok 则结束循环
					if (restful.getCode() == Restful.CODE_OK) {
						sseEmitter.send(restful);
						break;
					}
					// 未知状态则进行三次重试
					if (restful.getData().equals(JenkinsBuildStatusEnums.UNKNOWN.getStatus())) {
						unknownCount++;
						if (unknownCount >= 3) {
							sseEmitter.send(restful);
							break;
						}
						continue;
					}
					unknownCount = 0;
					// 是错误状态则结束循环
					if (restful.getData().equals(JenkinsBuildStatusEnums.ABORTED.getStatus())) {
						sseEmitter.send(Restful.error("应用暂停构建", restful.getData()));
						break;
					}
					if (restful.getData().equals(JenkinsBuildStatusEnums.FAILURE.getStatus())) {
						sseEmitter.send(Restful.error("应用构建失败", restful.getData()));
						break;
					}
					if (restful.getData().equals(Node.STATUS_STOPPING) || restful.getData().equals(Node.STATUS_EXIT)
							|| restful.getData().equals(Node.STATUS_EXIT_EXP)) {
						sseEmitter.send(Restful.error("应用已停止", restful.getData()));
						break;
					}
					if (restful.getData().equals(JenkinsBuildStatusEnums.BUILD.getStatus())) {
						sseEmitter.send(restful);
						continue;
					}
					sseEmitter.send(Restful.error("应用发布中", restful.getData()));
				}
			} catch (Exception e) {
				logger.error("获取应用状态失败，原因：" + e.getMessage());
				try {
					sseEmitter.send(Restful.error("获取应用状态失败", e.getMessage()));
				} catch (IOException ex) {
					e.printStackTrace();
				}
			} finally {
				sseEmitter.complete();
				RequestContextHolder.resetRequestAttributes();
			}
		});
		return sseEmitter;
	}

	@Override
	public Restful<List<ManageNodeVo>> getDeployableNodes() {
		ResponseEntity<ResultDto> manageNodes = registryApi.getManageNodes();
		if (!manageNodes.getStatusCode().equals(HttpStatus.OK) || Objects.isNull(manageNodes.getBody())) {
			return Restful.error("获取节点失败", null);
		}
		List<ManageNodeVo> data = JSON.parseArray(JSON.toJSONString(manageNodes.getBody().getData()),
				ManageNodeVo.class);
		// 节点管理器名称加上ip区分
		for (ManageNodeVo node : data) {
			node.setAppName(node.getIp() + "-" + node.getAppName());
		}
		return Restful.okWithData(data);
	}

	@Override
	public Restful<?> initFactoryStructure(String projectName, String mrcSceneId) {
		ResponseEntity<Restful<List<MrcSceneDto>>> mrcSceneTree = momrcApi.getMrcSceneTree(mrcSceneId);
		if (!mrcSceneTree.getStatusCode().equals(HttpStatus.OK) || Objects.isNull(mrcSceneTree.getBody())) {
			return Restful.error("获取场景树失败", null);
		}
		if (!NumberUtil.equals(mrcSceneTree.getBody().getCode(), HttpStatus.OK.value())) {
			return Restful.error("获取场景树失败：" + mrcSceneTree.getBody().getMsg(), null);
		}
		List<MrcSceneDto> list = mrcSceneTree.getBody().getData();

		Map<Long, String> mrcSceneIdMap = new HashMap<>();
		buildMrcSceneTree(list, mrcSceneIdMap, projectName);

		return Restful.ok("初始化成功");
	}

	
	/**
	 * 构建专业-->工厂树
	 * 
	 * @param list
	 */
	private void buildMrcSceneTree(List<MrcSceneDto> list, Map<Long, String> mrcSceneIdMap, String projectName) {
		if (Objects.isNull(list) || list.isEmpty()) {
			return;
		}
		// oml文件中加一个工厂模型
		OmlUtil.add(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.FACTORY_OPERATIONS, "工厂业务运行", "");

		for (MrcSceneDto mrcSceneDto : list) {
			FactoryCreateStrategy strategy = SpringContextUtil
					.getBean(mrcSceneDto.getType().getCreateStrategyBeanName(), FactoryCreateStrategy.class);
			strategy.create(projectName, mrcSceneDto, mrcSceneIdMap);

			buildMrcSceneTree(mrcSceneDto.getChildren(), mrcSceneIdMap, projectName);
		}
	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUrl
	 */
	private void syncIam(ProjectBaseSourceMetadata projectBaseSourceMetadata, String iamUrl) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		URI iamUri = URI.create(iamUrl);
		// 删除原有数据
		DasResponse<IamTypeDto> dasResponse = iamApi.findTypeByCode(iamUri, projectName).getBody();
		if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
			iamApi.delTypeByCode(iamUri, projectName);
		}
		// 添加IAM权限类型
		addIamType(projectBaseSourceMetadata, iamUri);
		// 扫描本地数据
		addIamPermission(projectBaseSourceMetadata, iamUri);

	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUri
	 */
	private void addIamPermission(ProjectBaseSourceMetadata projectBaseSourceMetadata, URI iamUri) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		OmlMetadata oml = OmlUtil.readOml(rootPath, projectName);
		Map<String, OmlMetadata.Reference> ref = oml.getReference();
		for (String key : ref.keySet()) {
			OmlMetadata.Reference omlRef = ref.get(key);
			String code = omlRef.getCode();
			String name = omlRef.getName();
			if (key.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
				IamUtil.addIamPermissionGroup(globalProperties, iamApi, projectName, code, name);
				IamUtil.addIamPermission(globalProperties, iamApi, projectName, code);
			}
		}

	}

	/**
	 * @param projectBaseSourceMetadata
	 * @param iamUri
	 */
	private void addIamType(ProjectBaseSourceMetadata projectBaseSourceMetadata, URI iamUri) {
		String projectName = projectBaseSourceMetadata.getProjectName();
		String projectAsName = projectBaseSourceMetadata.getProjectAsName();
		IamTypeDto iamTypeDto = new IamTypeDto();
		iamTypeDto.setCode(projectName);
		iamTypeDto.setName(projectAsName);
		iamTypeDto.setType("1");
		iamApi.addType(iamUri, iamTypeDto);
	}

	/**
	 * 移动biz下image文件夹到web/public中
	 */
	private void moveImage(String projectName, String bucketPath) {
		Path target = Paths.get(rootPath, projectName, ProjectConstants.WEB_PUBLIC_PARENT_FOLDER,
				ProjectConstants.PROJECT_IMAGE_BUCKET);
		FileUtil.del(target);
		Path source = FileUtil.mkdir(Paths.get(rootPath, projectName, bucketPath));
		FileUtil.copyContent(source, target);
	}

	/**
	 * 改变图片路径
	 * 
	 * @param projectName
	 * @param componentsMap
	 */
	private void changeImgPath(String projectName, List<Map<String, Object>> componentsMap) {
		String replacePath = globalProperties.getFileServer().getEndpointHost() + projectName;
		componentsMap.forEach(component -> {
			String source = JSONUtil.toJsonStr(component);
			source = source.replaceAll(replacePath, "/" + projectName + "-front");
			component.clear();
			Map<String, Object> map = JSONUtil.toBean(source, Map.class);
			component.putAll(map);
		});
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

	/**
	 * @param projectName
	 */
	private void deleteOldResource(String projectName) {
		String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
				.toString();
		File[] files = FileUtil.ls(webPath);
		for (File file : files) {
			FileUtil.del(file);
		}

	}

	/**
	 * 组装出码json
	 *
	 * @param projectName
	 * @return
	 */
	private Map<String, Object> assembleCompileJson(String projectName) {
		// 值为编码与名称与页面顶级场景名
		MultiValueMap<String, String> pagePathMap = new LinkedMultiValueMap<>();
		List<Map<String, Object>> componentsMap = new ArrayList<>();
		Map<String, Object> result = new HashMap<>();
//		List<Map<String, Object>> componentsTree = new ArrayList<>();
//		result.put("componentsMap", componentsMap);
//		result.put("componentsTree", componentsTree);
//		OmlMetadata omlMeta = OmlUtil.readOml(rootPath, projectName);
//		// 遍历所有页面
//		for (Map.Entry<String, OmlMetadata.Reference> entry : omlMeta.getReference().entrySet()) {
//			String code = entry.getKey();
//			if (!code.startsWith(Constants.PAGE_CODE_PREFIX_PG)) {
//				continue;
//			}
//			// 获取页面元数据
//			PageMetadata pageMetadata = getPageMetadata(omlMeta, projectName, code);
//			if (pageMetadata == null) {
//				continue;
//			}
//			dealPage(omlMeta, pageMetadata, pagePathMap, componentsMap, componentsTree, projectName, code);
//
//		}
//		result.put("version", WebConstants.PAGE_VERSION_DEFAULT);
//		result.put("i18n", new HashMap<>());
//		// 用于兼容以前代码
//		dealDefaultPage(componentsMap, componentsTree, projectName);
//		// 替换componentsTree中的绝对路径
//		changeImgPath(projectName, componentsTree);
		return Map.of("data", JSONUtil.toJsonStr(result), "pagePath", pagePathMap);
	}

	/**
	 * @param omlMeta
	 * @param pageMetadata
	 * @param pagePathMap
	 * @param componentsMap
	 * @param componentsTree
	 * @param projectName
	 * @param code           每个页面处理逻辑
	 */
//	private void dealPage(OmlMetadata omlMeta, PageMetadata pageMetadata, MultiValueMap<String, String> pagePathMap,
//			List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree, String projectName,
//			String code) {
//		File pageInfoFile = getPageInfoFile(omlMeta, projectName, code);
//		// 获取页面的顶级场景
//		OmlMetadata.Reference sceneReference = getTopSceneWithPage(omlMeta, projectName, code);
//		// 页面本身数据
//		PageMetadata.Source pageSource = pageMetadata.getSource();
//		addPagePathMap(pagePathMap, code, pageMetadata.getMeta().getName(), sceneReference);
//		addPageComponentsMap(componentsMap, pageSource.getComponentsMap());
//		// 页面逻辑流内容转换到页面文件上
//		List<PageComponentsTreeMetadata> sourceTree = Optional.ofNullable(pageSource.getComponentsTree())
//				.orElse(new ArrayList<>());
//		List<PageCompMetadata> pageCompMetadata = Optional.ofNullable(pageMetadata.getComponent())
//				.orElse(new ArrayList<>());
//		TransformUtil.transformPageFlowJsMethod(pageInfoFile.getParent(), sourceTree, pageCompMetadata);
//		addComponentsTree(componentsTree, sourceTree, code);
//
//	}

	/**
	 * 处理默认页面
	 */
	private void dealDefaultPage(List<Map<String, Object>> componentsMap, List<Map<String, Object>> componentsTree,
			String projectName) {
		OutputCodeStrategy outputCodeStrategy = SpringContextUtil.getBean(WebConstants.LOGIN_PAGE_INFO,
				OutputCodeStrategy.class);
		outputCodeStrategy.dealPageInfo(componentsMap, componentsTree, projectName);
		// 有单独设置主页面方才出码
		WebConfigDto webConfigDto = web(projectName).getData();
		if (CharSequenceUtil.isNotEmpty(webConfigDto.getMain())) {
			// 单独处理主页面，router设为/main
			outputCodeStrategy = SpringContextUtil.getBean(WebConstants.MAIN_PAGE_INFO, OutputCodeStrategy.class);
			outputCodeStrategy.dealPageInfo(componentsMap, componentsTree, projectName);
		}
	}

	/**
	 * @param componentsMap
	 * @param pageComponetsMap
	 */
	private void addPageComponentsMap(List<Map<String, Object>> componentsMap,
			List<Map<String, Object>> pageComponetsMap) {
		if (CollUtil.isNotEmpty(pageComponetsMap)) {
			componentsMap.addAll(pageComponetsMap);
		}
	}

	/**
	 * @param pagePathMap
	 * @param code
	 * @param pageName
	 * @param sceneReference
	 */
	private void addPagePathMap(MultiValueMap<String, String> pagePathMap, String code, String pageName,
			Reference sceneReference) {
		// code = code.replace(".", "_");
		pagePathMap.add(code, code);
		pagePathMap.add(code, pageName);
		pagePathMap.add(code, sceneReference.getCode());
		pagePathMap.add(code, sceneReference.getName());
	}

	/**
	 * 获取页面顶级场景
	 */
	private Reference getTopSceneWithPage(OmlMetadata omlMeta, String projectName, String code) {
		String sceneUnitCode = omlMeta.getReference().get(code).getBelong();
		OmlMetadata.Reference sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneUnitCode);
		// 获取页面的顶级场景
		String sceneBelong = sceneReference.getBelong();
		while (!sceneBelong.startsWith(Constants.SUB_DOMAIN_CODE_PREFIX_ZY)) {
			sceneReference = OmlUtil.readOmlReferenceByCode(omlMeta, sceneBelong);
			sceneBelong = sceneReference.getBelong();
		}
		return sceneReference;
	}

	/**
	 * 获取页面元数据
	 */
//	private PageMetadata getPageMetadata(OmlMetadata omlMeta, String projectName, String code) {
//		File pageInfoFile = getPageInfoFile(omlMeta, projectName, code);
//		if (!pageInfoFile.exists()) {
//			return null;
//		}
//		String content = FileUtil.readString(pageInfoFile, CharsetUtil.CHARSET_UTF_8);
//		// JSONUtil.toBean(content, PageMetadata.class);
//		PageMetadata pageMetadata = JSON.parseObject(content, PageMetadata.class);
//		if (pageMetadata == null) {
//			return pageMetadata;
//		}
//		PageMetadata.Source pageSource = pageMetadata.getSource();
//		// 页面元数据为空
//		if (pageSource == null || CharSequenceUtil.isEmpty(pageSource.getVersion())) {
//			pageSource = PageUtil.getBlankPageMetadata().getSource();
//			pageMetadata.setSource(pageSource);
//		}
//		return pageMetadata;
//	}

	private File getPageInfoFile(OmlMetadata omlMeta, String projectName, String code) {
		String sceneUnitCode = omlMeta.getReference().get(code).getBelong();
		String sceneCode = omlMeta.getReference().get(sceneUnitCode).getBelong();
		File pageInfoFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
				sceneUnitCode, code + Constants.SUFFIX_PAGE_INFO).toFile();
		return pageInfoFile;
	}

	/**
	 * 向组件树中增加值
	 */
//	private void addComponentsTree(List<Map<String, Object>> componentsTree,
//			List<PageComponentsTreeMetadata> sourceTree, String code) {
//		List<Map<String, Object>> componetTree = convertedComponentsTree(sourceTree);
//		if (CollUtil.isNotEmpty(componetTree)) {
//			Map<String, Object> validPageComponetsTree = componetTree.get(0);
//			Map<String, String> router = new HashMap<>();
//			router.put("router", code);
//			validPageComponetsTree.put("meta", router);
//			// validPageComponetsTree.put("fileName", pageName);
//			validPageComponetsTree.put("fileName", code);
//			componentsTree.add(validPageComponetsTree);
//		}
//	}

//	private List<Map<String, Object>> convertedComponentsTree(List<PageComponentsTreeMetadata> sourceTree) {
//		if (CollUtil.isEmpty(sourceTree)) {
//			return new ArrayList<>();
//		}
//		List<Map<String, Object>> componetsTree = new ArrayList<>();
//		for (PageComponentsTreeMetadata componentsTreeMetadata : sourceTree) {
//			componetsTree.add(BeanUtil.beanToMap(componentsTreeMetadata));
//		}
//		return componetsTree;
//	}

	/**
	 * 出码
	 *
	 * @param projectName
	 * @param json
	 */
	private Restful<String> executeComplie(String projectName, String json) {
		// tmp文件路径
		String tmpFilePath = Paths
				.get(rootPath, projectName, ProjectConstants.TMP_DIR, projectName + ProjectConstants.SUFFIX_JSON)
				.toString();
		File file = FileUtil.writeUtf8String(json, FileUtil.touch(tmpFilePath));
		// 生成目标地址
		String dstPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
				.toString();
		// 采用icejs3时不需要进行后置处理，但无法指定编译目录等
		String[] commands = { SystemUtil.getOsInfo().isWindows() ? "npx.cmd" : "npx", "@alilc/lowcode-code-generator",
				"-i", file.getName(), "-o", dstPath, "-s", "icejs" };
		// 执行命令
		try {
			String consoleResult = CmdUtil.cmdByFolder(commands, file.getParent());
			if (CharSequenceUtil.isNotEmpty(consoleResult)) {
				logger.error(consoleResult);
				return Restful.<String>builder().code(Restful.CODE_ERROR).data("出码错误：" + consoleResult).build();
			}
		} catch (Exception e) {
			logger.error("执行出码命令报错", e);
			return Restful.<String>builder().code(Restful.CODE_ERROR).data("执行出码命令报错：" + e.getMessage()).build();
		} finally {
			// 删除临时文件
			FileUtil.del(file);
		}

		return Restful.<String>builder().data(dstPath).build();
	}

	/**
	 * 出码后对文件进行处理
	 *
	 * @param dstPath
	 */
	private void compileAfter(String projectName, String dstPath, MultiValueMap<String, String> pagePathMap) {
		List<File> files = getFiles(dstPath);
		// 对每一个file进行操作
		for (File file : files) {
			OutputCodeStrategy outputCodeStrategy = WebOutputFactory.getCodeStrategy(projectName, file);
			if (outputCodeStrategy == null) {
				continue;
			}
			outputCodeStrategy.recompile(projectName, file, pagePathMap);
		}
	}

	/**
	 * web/public目录增加模板
	 *
	 * @param projectName
	 */
	private void addPublic(String projectName) {
		BaseProjectMetadata baseProjectMetadata = ProjectUtil.readDotProject(rootPath, projectName);
		String projectAsName = baseProjectMetadata.getProjectAsName();
		InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_DESCRIPTION__CLASSPATH);
		String[] values = IoUtil.readUtf8(in).split(",");

		String webPath = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB)
				.toString();
		if (CharSequenceUtil.isEmpty(projectAsName)) {
			projectAsName = projectName;
		}
		for (String value : values) {
			value = value.trim();
			if ("base.js".equals(value)) {
				downloadBaseJs(webPath, value);
				continue;
			}
			InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_CLASSPATH + value);
			if (value.equals("index.html")) {
				String content = IoUtil.read(item, CharsetUtil.CHARSET_UTF_8);
				content = content.replace("${projectName}", projectAsName);
				FileUtil.writeString(content, Paths.get(webPath, WebConstants.PUBLIC, value).toString(),
						CharsetUtil.CHARSET_UTF_8);
				continue;
			} else if (value.equals("ip.js")) {
				String content = IoUtil.read(item, CharsetUtil.CHARSET_UTF_8);
				content = content.replace("${gateway.das.sunsheen.cn}", baseProjectMetadata.getGatewayUrl());
				content = content.replace("${iam.das.sunsheen.cn}", baseProjectMetadata.getIamUrl());
				content = content.replace("${default_prefix}", baseProjectMetadata.getServiceUrl());
				FileUtil.writeString(content, Paths.get(webPath, WebConstants.PUBLIC, value).toString(),
						CharsetUtil.CHARSET_UTF_8);
				continue;
			}

			FileUtil.writeFromStream(item, Paths.get(webPath, WebConstants.PUBLIC, value).toString());
		}
	}

	private void downloadBaseJs(String webPath, String value) {
		Resource baseJs = baseSourceApi.findBaseJs();
		if (baseJs.exists()) {
			try {
				FileUtil.writeFromStream(baseJs.getInputStream(),
						Paths.get(webPath, WebConstants.PUBLIC, value).toString());
			} catch (IOException e) {
				logger.error("获取base.js流异常");
				throw new RuntimeException(e);
			}
			return;
		}
		logger.error("资源库中base.js文件不存在!");
		// 这里不continue，找不到就获取曾经的base.js
		InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PUBLIC_CLASSPATH + value);
		FileUtil.writeFromStream(item, Paths.get(webPath, WebConstants.PUBLIC, value).toString());
	}

	/**
	 * web/src目录下增加模板
	 *
	 * @param projectName
	 */
	private void addSrc(String projectName) {
		InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_SRC_DESCRIPTION__CLASSPATH);
		String[] values = IoUtil.readUtf8(in).split(",");
		String webSrcPath = Paths
				.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.WEB_SRC).toString();
		for (String value : values) {
			value = value.trim();
			InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_SRC_CLASSPATH + value);
			FileUtil.writeFromStream(item, Paths.get(webSrcPath, value).toString());
		}
	}

	/**
	 * 页面增加工作流相关
	 *
	 * @param projectName
	 */
	private void addPm(String projectName) {
		InputStream in = ResourceUtil.getStream(ProjectConstants.WEB_PM_DESCRIPTION__CLASSPATH);
		String[] values = IoUtil.readUtf8(in).split(",");

		File file = FileUtil.mkdir(
				Paths.get(rootPath, projectName, ProjectConstants.WEB_SRC_PAGES_PARENT_FOLDER, ProjectConstants.TODO)
						.toFile());
		for (String value : values) {
			value = value.trim();
			InputStream item = ResourceUtil.getStream(ProjectConstants.WEB_PM_CLASSPATH + value);
			FileUtil.writeFromStream(item, Paths.get(file.getAbsolutePath(), value).toString());
		}
	}

	/**
	 * 获取全部文件
	 *
	 * @param dstPath
	 * @return
	 */
	private List<File> getFiles(String dstPath) {
		File[] list = FileUtil.ls(dstPath);
		List<File> result = new ArrayList<>();
		for (File file : list) {
			if (file.isDirectory()) {
				result.addAll(getFiles(file.getAbsolutePath()));
			}
			result.add(file);
		}

		return result;
	}

	@Override
	public Restful delete(String projectName, String creator) {
		File project = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName)).toFile();
		if (!project.exists()) {
			return Restful.<String>builder().code(Restful.CODE_ERROR).data("工作空间[" + projectName + "]不存在!").build();
		}
		String nowDateProjectName = projectName + "_"
				+ DateUtil.format(DateUtil.date(), DatePattern.PURE_DATETIME_FORMAT);
		File recycleBin = Paths.get(globalProperties.getProject().getRecycleBin(), nowDateProjectName).toFile();
		URI iamUri = ProjectUtil.findIamUri(globalProperties, rootPath, projectName);
		// 做逻辑删除,执行挪移操作.
		FileUtil.move(project, recycleBin, true);
		logger.info("工作空间[" + projectName + "]删除成功!");
		try {
			ResponseEntity<DasResponse<IamTypeDto>> dasResponseResponseEntity = iamApi.findTypeByCode(iamUri,
					projectName);
			DasResponse dasResponse = dasResponseResponseEntity.getBody();
			if (dasResponse.getStatus() && ObjectUtil.isNotEmpty(dasResponse.getData())) {
				iamApi.delTypeByCode(iamUri, projectName);
				logger.info("权限类型[" + projectName + "]删除成功!");
			}
            // 删除用户对该工程的权限
            iamApi.delPermission(iamUri, projectName, globalProperties.getIam().getProjectPermissionTypeCode());
		} catch (Exception e) {
			logger.warn("删除权限类型异常,{}", e.getMessage());
		}
		String frontName = StringFactory.getProjectFrontName(projectName);
		String backendName = StringFactory.getProjectBackendName(projectName);

		if (ObjectUtil.isNotEmpty(jenkinsService)) {
			Restful<Boolean> restful = jenkinsService.isJobExist(frontName);
			if (restful.getData()) {
				jenkinsService.delJob(frontName);
			}
			// 删除后端jenkins
			restful = jenkinsService.isJobExist(backendName);
			if (restful.getData()) {
				jenkinsService.delJob(backendName);
				logger.info("Jenkins[" + projectName + "]删除成功!");
			}
		}
		if (ObjectUtil.isNotEmpty(repositoryService)) {
			Restful<Boolean> result = repositoryService.isReposExistInOrg(frontName, gogsProperties.getOrgName());
			if (result.getData()) {
				repositoryService.delOrgRepos(frontName, gogsProperties.getOrgName());
			}
			result = repositoryService.isReposExistInOrg(backendName, gogsProperties.getOrgName());
			if (result.getData()) {
				repositoryService.delOrgRepos(backendName, gogsProperties.getOrgName());
				logger.info("代码仓库[" + projectName + "]删除成功!");
			}
		}
		try {
			// 下线hkdas上的应用
			registryApi.appStopByAppCode(frontName);
			registryApi.appStopByAppCode(backendName);
			// 删除应用
			registryApi.delAppByAppCode(frontName);
			registryApi.delAppByAppCode(backendName);
		}catch (Exception e) {
			logger.error("下线应用失败，请手动在HKDAS下线");
		}


		try {
			notificationService.deleteProject(projectName, creator);
		} catch (Exception e) {
			logger.warn("删除通知异常,{}", e.getMessage());
		}

		return Restful.builder().msg("[" + projectName + "]删除成功!").build();
	}

	@Override
	public Restful view(String projectName, String type, String nodeCode) {
		ViewStrategy viewStrategy = applicationContext.getBean(type, ViewStrategy.class);
		ViewBaseDto viewBaseDto = viewStrategy.view(rootPath, projectName, nodeCode);
		return Restful.<ViewBaseDto>builder().msg("工程视图读取成功").data(viewBaseDto).build();
	}

	@Override
	public Restful<WebConfigDto> web(String projectName) {
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB)
				.toFile();
		file = FileUtil.touch(file);
		WebConfigDto webConfigDto = FileUtil.readJsonToBean(file, WebConfigDto.class);
		if (webConfigDto == null) {
			webConfigDto = new WebConfigDto();
			webConfigDto.setDisplay(DisplayEnums.SINGLE.getValue());
			webConfigDto.setLogin(ProjectConstants.LOGIN_JSON);
			FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
		}
		return Restful.<WebConfigDto>builder().msg("获取工程前端配置成功").data(webConfigDto).build();
	}

	@Override
	public Restful web(WebConfigDto webConfigDto) {
		String projectName = webConfigDto.getProjectName();
		File file = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_WEB)
				.toFile();
		file = FileUtil.touch(file);
		FileUtil.writeString(JSONUtil.toJsonStr(webConfigDto), file, CharsetUtil.CHARSET_UTF_8);
		return Restful.builder().msg("配置工程前端成功").build();
	}

	@Override
	public Restful web(String projectName, String mode) {
		WebStrtegy webStrtegy = applicationContext.getBean(mode, WebStrtegy.class);
		return webStrtegy.getWebData(PathFactory.getProjectWorkPath(rootPath, projectName),
				StringFactory.getProjectFrontName(projectName));
	}

}
